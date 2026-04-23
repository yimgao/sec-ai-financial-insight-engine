package com.yimgao.springbootvue.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
@EnableConfigurationProperties({SecApiProperties.class, DeepSeekProperties.class})
public class AppConfig {
    @Bean
    public RestClient secRestClient(SecApiProperties secApiProperties) {
        return RestClient.builder()
                .baseUrl(secApiProperties.baseUrl())
                .defaultHeader("User-Agent", secApiProperties.userAgent())
                .build();
    }

    @Bean
    public RestClient deepSeekRestClient(DeepSeekProperties deepSeekProperties) {
        return RestClient.builder()
                .baseUrl(deepSeekProperties.baseUrl())
                .defaultHeader("Authorization", "Bearer " + deepSeekProperties.apiKey())
                .build();
    }
}
