package com.yimgao.springbootvue.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "deepseek.api")
public record DeepSeekProperties(
        String baseUrl,
        String apiKey,
        String model,
        int connectTimeoutSeconds,
        int readTimeoutSeconds
) {
}
