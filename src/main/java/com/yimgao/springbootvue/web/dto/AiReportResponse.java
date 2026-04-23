package com.yimgao.springbootvue.web.dto;

public record AiReportResponse(
        Long reportId,
        String company,
        String modelVersion,
        String content
) {
}
