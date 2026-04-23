package com.yimgao.springbootvue.service.impl;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;

class PromptBuilderTest {
    @Test
    void buildContainsTickerAndMetrics() {
        String prompt = PromptBuilder.build(
                "NVIDIA CORP",
                "NVDA",
                Map.of(2024, new BigDecimal("1000.12")),
                Map.of(2024, new BigDecimal("300.45"))
        );
        assertTrue(prompt.contains("NVDA"));
        assertTrue(prompt.contains("1000.12"));
        assertTrue(prompt.contains("300.45"));
    }
}
