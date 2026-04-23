package com.yimgao.springbootvue.controller;

import com.yimgao.springbootvue.common.ApiResponse;
import com.yimgao.springbootvue.service.FinanceSyncService;
import com.yimgao.springbootvue.web.dto.SyncResultResponse;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/finance")
public class FinanceController {
    private final FinanceSyncService financeSyncService;

    public FinanceController(FinanceSyncService financeSyncService) {
        this.financeSyncService = financeSyncService;
    }

    @PostMapping("/sync/{ticker}")
    public ApiResponse<SyncResultResponse> sync(@PathVariable String ticker) {
        SyncResultResponse response = financeSyncService.syncByTicker(ticker);
        return ApiResponse.success("财务数据同步完成", response);
    }
}
