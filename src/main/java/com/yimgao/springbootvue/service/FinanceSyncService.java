package com.yimgao.springbootvue.service;

import com.yimgao.springbootvue.web.dto.SyncResultResponse;

public interface FinanceSyncService {
    SyncResultResponse syncByTicker(String ticker);
}
