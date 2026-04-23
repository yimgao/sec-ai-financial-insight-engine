package com.yimgao.springbootvue.service;

import com.yimgao.springbootvue.web.dto.AiReportResponse;
import com.yimgao.springbootvue.web.dto.HistoryReportResponse;

import java.util.List;

public interface AiAnalysisService {
    AiReportResponse analyze(String ticker, Integer year);
    List<HistoryReportResponse> history(String ticker);
}
