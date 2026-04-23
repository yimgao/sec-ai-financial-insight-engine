package com.yimgao.springbootvue.service.impl;

import com.yimgao.springbootvue.domain.entity.Company;
import com.yimgao.springbootvue.exception.NotFoundException;
import com.yimgao.springbootvue.repository.CompanyRepository;
import com.yimgao.springbootvue.service.CompanyService;
import com.yimgao.springbootvue.web.dto.CompanyResponse;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class CompanyServiceImpl implements CompanyService {
    private final CompanyRepository companyRepository;
    private final StringRedisTemplate redisTemplate;

    public CompanyServiceImpl(CompanyRepository companyRepository, StringRedisTemplate redisTemplate) {
        this.companyRepository = companyRepository;
        this.redisTemplate = redisTemplate;
    }

    @Override
    public CompanyResponse getCompany(String ticker) {
        String normalizedTicker = ticker.toUpperCase();
        Company company = companyRepository.findByTicker(normalizedTicker).orElseGet(() -> createFromCache(normalizedTicker));
        if (company == null) {
            throw new NotFoundException("未找到该股票代码对应的公司信息");
        }
        return new CompanyResponse(company.getId(), company.getCik(), company.getTicker(), company.getName(), company.getIndustry());
    }

    private Company createFromCache(String ticker) {
        String cik = redisTemplate.opsForValue().get("ticker:" + ticker);
        if (cik == null) {
            return null;
        }
        String name = redisTemplate.opsForValue().get("ticker:title:" + ticker);
        Company company = new Company();
        company.setTicker(ticker);
        company.setCik(cik);
        company.setName(name == null || name.isBlank() ? ticker : name);
        company.setIndustry("UNKNOWN");
        return companyRepository.save(company);
    }
}
