package com.yimgao.springbootvue.service;

import com.yimgao.springbootvue.web.dto.CompanyResponse;

public interface CompanyService {
    CompanyResponse getCompany(String ticker);
}
