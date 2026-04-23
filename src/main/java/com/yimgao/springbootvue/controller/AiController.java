package com.yimgao.springbootvue.controller;

import com.yimgao.springbootvue.common.ApiResponse;
import com.yimgao.springbootvue.service.AiAnalysisService;
import com.yimgao.springbootvue.web.dto.AiReportResponse;
import com.yimgao.springbootvue.web.dto.HistoryReportResponse;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/ai")
public class AiController {
    private final AiAnalysisService aiAnalysisService;

    public AiController(AiAnalysisService aiAnalysisService) {
        this.aiAnalysisService = aiAnalysisService;
    }

    @PostMapping("/analyze/{ticker}")
    public ApiResponse<AiReportResponse> analyze(@PathVariable String ticker, @RequestParam(required = false) Integer year) {
        return ApiResponse.success(aiAnalysisService.analyze(ticker, year));
    }

    @GetMapping("/reports/{ticker}")
    public ApiResponse<List<HistoryReportResponse>> reports(@PathVariable String ticker) {
        return ApiResponse.success(aiAnalysisService.history(ticker));
    }
}
