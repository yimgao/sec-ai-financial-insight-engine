package com.yimgao.springbootvue.web.dto;

import java.time.Instant;

public record HistoryReportResponse(
        Long reportId,
        Instant createdAt,
        String summaryPreview
) {
}
