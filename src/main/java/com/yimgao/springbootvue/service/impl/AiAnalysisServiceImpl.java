package com.yimgao.springbootvue.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yimgao.springbootvue.config.DeepSeekProperties;
import com.yimgao.springbootvue.domain.entity.AnalysisReport;
import com.yimgao.springbootvue.domain.entity.Company;
import com.yimgao.springbootvue.domain.entity.FinancialFact;
import com.yimgao.springbootvue.exception.BadRequestException;
import com.yimgao.springbootvue.exception.ExternalServiceException;
import com.yimgao.springbootvue.exception.NotFoundException;
import com.yimgao.springbootvue.repository.AnalysisReportRepository;
import com.yimgao.springbootvue.repository.CompanyRepository;
import com.yimgao.springbootvue.repository.FinancialFactRepository;
import com.yimgao.springbootvue.service.AiAnalysisService;
import com.yimgao.springbootvue.web.dto.AiReportResponse;
import com.yimgao.springbootvue.web.dto.HistoryReportResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.*;

@Service
public class AiAnalysisServiceImpl implements AiAnalysisService {
    private static final String REPORT_TYPE = "10-K_SUMMARY";
    private final CompanyRepository companyRepository;
    private final FinancialFactRepository financialFactRepository;
    private final AnalysisReportRepository analysisReportRepository;
    private final RestClient deepSeekRestClient;
    private final DeepSeekProperties deepSeekProperties;
    private final ObjectMapper objectMapper;

    public AiAnalysisServiceImpl(CompanyRepository companyRepository, FinancialFactRepository financialFactRepository, AnalysisReportRepository analysisReportRepository, @Qualifier("deepSeekRestClient") RestClient deepSeekRestClient, DeepSeekProperties deepSeekProperties, ObjectMapper objectMapper) {
        this.companyRepository = companyRepository;
        this.financialFactRepository = financialFactRepository;
        this.analysisReportRepository = analysisReportRepository;
        this.deepSeekRestClient = deepSeekRestClient;
        this.deepSeekProperties = deepSeekProperties;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional
    public AiReportResponse analyze(String ticker, Integer year) {
        if (deepSeekProperties.apiKey() == null || deepSeekProperties.apiKey().isBlank()) {
            throw new BadRequestException("未配置 DEEPSEEK_API_KEY");
        }
        Company company = companyRepository.findByTicker(ticker.toUpperCase())
                .orElseThrow(() -> new NotFoundException("未找到该股票代码对应的公司信息"));
        Map<Integer, BigDecimal> rev = new HashMap<>();
        Map<Integer, BigDecimal> net = new HashMap<>();
        extractFacts(company, rev, net);
        if (year != null) {
            rev.keySet().removeIf(y -> !y.equals(year));
            net.keySet().removeIf(y -> !y.equals(year));
        }
        String prompt = PromptBuilder.build(company.getName(), company.getTicker(), rev, net);
        String content = callDeepSeek(prompt);
        AnalysisReport report = new AnalysisReport();
        report.setCompany(company);
        report.setReportType(REPORT_TYPE);
        report.setContent(content);
        report.setModelVersion(deepSeekProperties.model());
        analysisReportRepository.save(report);
        return new AiReportResponse(report.getId(), company.getName(), report.getModelVersion(), content);
    }

    @Override
    public List<HistoryReportResponse> history(String ticker) {
        Company company = companyRepository.findByTicker(ticker.toUpperCase())
                .orElseThrow(() -> new NotFoundException("未找到该股票代码对应的公司信息"));
        return analysisReportRepository.findByCompanyOrderByCreatedAtDesc(company)
                .stream()
                .map(report -> new HistoryReportResponse(
                        report.getId(),
                        report.getCreatedAt(),
                        report.getContent().length() > 60 ? report.getContent().substring(0, 60) + "..." : report.getContent()
                ))
                .toList();
    }

    private void extractFacts(Company company, Map<Integer, BigDecimal> rev, Map<Integer, BigDecimal> net) {
        List<FinancialFact> facts = financialFactRepository.findByCompanyAndFactNameInOrderByFiscalYearDesc(
                company, List.of("Revenues", "RevenueFromContractWithCustomerExcludingAssessedTax", "NetIncomeLoss")
        );
        for (FinancialFact fact : facts) {
            if ("NetIncomeLoss".equals(fact.getFactName())) {
                net.putIfAbsent(fact.getFiscalYear(), fact.getValue());
            } else {
                rev.putIfAbsent(fact.getFiscalYear(), fact.getValue());
            }
        }
    }

    private String callDeepSeek(String prompt) {
        try {
            Map<String, Object> body = Map.of(
                    "model", deepSeekProperties.model(),
                    "messages", List.of(Map.of("role", "user", "content", prompt)),
                    "temperature", 0.3
            );
            String response = deepSeekRestClient.post()
                    .uri("/chat/completions")
                    .body(body)
                    .retrieve()
                    .body(String.class);
            JsonNode root = objectMapper.readTree(response);
            return root.path("choices").path(0).path("message").path("content").asText("分析失败，请稍后重试。");
        } catch (Exception ex) {
            throw new ExternalServiceException("DeepSeek 调用失败", ex);
        }
    }
}
