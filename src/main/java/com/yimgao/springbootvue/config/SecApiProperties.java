package com.yimgao.springbootvue.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "sec.api")
public record SecApiProperties(
        String baseUrl,
        String tickerMapUrl,
        String userAgent,
        long minRequestIntervalMs
) {
}
