package com.yimgao.springbootvue.service.impl;

import java.math.BigDecimal;
import java.util.Map;
import java.util.TreeSet;

public final class PromptBuilder {
    private PromptBuilder() {
    }

    public static String build(String companyName, String ticker, Map<Integer, BigDecimal> revenueByYear, Map<Integer, BigDecimal> netByYear) {
        StringBuilder sb = new StringBuilder();
        sb.append("你是一位资深华尔街美股分析师。以下是公司 ")
                .append(companyName).append(" (").append(ticker).append(") 过去三年的核心财务数据：\n");
        TreeSet<Integer> years = new TreeSet<>(revenueByYear.keySet());
        years.addAll(netByYear.keySet());
        years.descendingSet().stream().limit(3).sorted().forEach(year -> {
            sb.append("- ").append(year).append("年：营收 ")
                    .append(revenueByYear.getOrDefault(year, BigDecimal.ZERO))
                    .append("，净利润 ")
                    .append(netByYear.getOrDefault(year, BigDecimal.ZERO))
                    .append("\n");
        });
        sb.append("\n请基于上述数据：\n");
        sb.append("1. 总结营收和利润增长趋势。\n");
        sb.append("2. 评估盈利能力变化。\n");
        sb.append("3. 给出简练中文风险提示。\n");
        return sb.toString();
    }
}
