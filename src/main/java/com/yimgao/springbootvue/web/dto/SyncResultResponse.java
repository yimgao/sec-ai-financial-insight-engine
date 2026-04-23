package com.yimgao.springbootvue.web.dto;

public record SyncResultResponse(
        String ticker,
        int newFactsInserted,
        String lastFiledDate
) {
}
