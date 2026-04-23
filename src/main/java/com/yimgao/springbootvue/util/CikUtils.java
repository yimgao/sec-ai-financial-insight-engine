package com.yimgao.springbootvue.util;

public final class CikUtils {
    private CikUtils() {
    }

    public static String normalize(String cikRaw) {
        if (cikRaw == null || cikRaw.isBlank()) {
            throw new IllegalArgumentException("CIK 不能为空");
        }
        String digits = cikRaw.trim();
        if (!digits.matches("\\d+")) {
            throw new IllegalArgumentException("CIK 必须是数字");
        }
        return String.format("%010d", Long.parseLong(digits));
    }
}
