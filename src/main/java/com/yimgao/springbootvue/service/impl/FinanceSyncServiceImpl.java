package com.yimgao.springbootvue.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yimgao.springbootvue.config.SecApiProperties;
import com.yimgao.springbootvue.domain.entity.Company;
import com.yimgao.springbootvue.domain.entity.FinancialFact;
import com.yimgao.springbootvue.exception.ExternalServiceException;
import com.yimgao.springbootvue.exception.NotFoundException;
import com.yimgao.springbootvue.repository.CompanyRepository;
import com.yimgao.springbootvue.repository.FinancialFactRepository;
import com.yimgao.springbootvue.service.FinanceSyncService;
import com.yimgao.springbootvue.util.CikUtils;
import com.yimgao.springbootvue.web.dto.SyncResultResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Iterator;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class FinanceSyncServiceImpl implements FinanceSyncService {
    private final CompanyRepository companyRepository;
    private final FinancialFactRepository financialFactRepository;
    private final StringRedisTemplate redisTemplate;
    private final RestClient secRestClient;
    private final SecApiProperties secApiProperties;
    private final ObjectMapper objectMapper;
    private final AtomicLong lastCallMs = new AtomicLong(0);

    public FinanceSyncServiceImpl(CompanyRepository companyRepository, FinancialFactRepository financialFactRepository, StringRedisTemplate redisTemplate, @Qualifier("secRestClient") RestClient secRestClient, SecApiProperties secApiProperties, ObjectMapper objectMapper) {
        this.companyRepository = companyRepository;
        this.financialFactRepository = financialFactRepository;
        this.redisTemplate = redisTemplate;
        this.secRestClient = secRestClient;
        this.secApiProperties = secApiProperties;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional
    public SyncResultResponse syncByTicker(String ticker) {
        String normalizedTicker = ticker.toUpperCase();
        Company company = companyRepository.findByTicker(normalizedTicker).orElseGet(() -> createCompany(normalizedTicker));
        String cik = company.getCik();
        String payload = fetchCompanyFacts(cik);
        return parseAndSave(company, normalizedTicker, payload);
    }

    private Company createCompany(String ticker) {
        String cik = redisTemplate.opsForValue().get("ticker:" + ticker);
        if (cik == null) {
            throw new NotFoundException("未找到该股票代码对应的公司信息");
        }
        Company company = new Company();
        company.setTicker(ticker);
        company.setCik(cik);
        company.setName(redisTemplate.opsForValue().get("ticker:title:" + ticker));
        company.setIndustry("UNKNOWN");
        return companyRepository.save(company);
    }

    private String fetchCompanyFacts(String cik) {
        throttle();
        String safeCik = CikUtils.normalize(cik);
        try {
            return secRestClient.get()
                    .uri("/CIK" + safeCik + ".json")
                    .retrieve()
                    .body(String.class);
        } catch (Exception ex) {
            throw new ExternalServiceException("SEC 数据拉取失败", ex);
        }
    }

    private synchronized void throttle() {
        long now = System.currentTimeMillis();
        long elapsed = now - lastCallMs.get();
        long min = secApiProperties.minRequestIntervalMs();
        if (elapsed < min) {
            try {
                Thread.sleep(min - elapsed);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }
        lastCallMs.set(System.currentTimeMillis());
    }

    private SyncResultResponse parseAndSave(Company company, String ticker, String payload) {
        try {
            JsonNode root = objectMapper.readTree(payload);
            JsonNode usGaap = root.path("facts").path("us-gaap");
            int inserted = 0;
            LocalDate latest = null;
            Iterator<String> factNames = usGaap.fieldNames();
            while (factNames.hasNext()) {
                String factName = factNames.next();
                JsonNode unitsNode = usGaap.path(factName).path("units");
                Iterator<String> units = unitsNode.fieldNames();
                while (units.hasNext()) {
                    String unit = units.next();
                    for (JsonNode item : unitsNode.path(unit)) {
                        int year = item.path("fy").asInt(0);
                        if (year == 0) {
                            continue;
                        }
                        String period = item.path("fp").asText("FY");
                        LocalDate filed = LocalDate.parse(item.path("filed").asText("1970-01-01"));
                        boolean exists = financialFactRepository.existsByCompanyAndFactNameAndFiscalYearAndFiscalPeriodAndFiledDate(
                                company, factName, year, period, filed
                        );
                        if (exists) {
                            continue;
                        }
                        FinancialFact fact = new FinancialFact();
                        fact.setCompany(company);
                        fact.setFactName(factName);
                        fact.setUnit(unit);
                        fact.setFiscalYear(year);
                        fact.setFiscalPeriod(period);
                        fact.setFiledDate(filed);
                        fact.setValue(new BigDecimal(item.path("val").asText("0")));
                        financialFactRepository.save(fact);
                        inserted++;
                        if (latest == null || filed.isAfter(latest)) {
                            latest = filed;
                        }
                    }
                }
            }
            return new SyncResultResponse(ticker, inserted, latest == null ? null : latest.toString());
        } catch (Exception ex) {
            throw new ExternalServiceException("SEC 数据解析失败", ex);
        }
    }
}
