package com.yimgao.springbootvue.web.dto;

public record CompanyResponse(
        Long id,
        String cik,
        String ticker,
        String name,
        String industry
) {
}
