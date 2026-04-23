package com.yimgao.springbootvue.controller;

import com.yimgao.springbootvue.common.ApiResponse;
import com.yimgao.springbootvue.service.CompanyService;
import com.yimgao.springbootvue.web.dto.CompanyResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/companies")
public class CompanyController {
    private final CompanyService companyService;

    public CompanyController(CompanyService companyService) {
        this.companyService = companyService;
    }

    @GetMapping("/{ticker}")
    public ApiResponse<CompanyResponse> getCompany(@PathVariable String ticker) {
        return ApiResponse.success(companyService.getCompany(ticker));
    }
}
