package com.yimgao.springbootvue.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yimgao.springbootvue.config.SecApiProperties;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@Profile("!test")
public class TickerCacheLoader implements ApplicationRunner {
    private final SecApiProperties secApiProperties;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public TickerCacheLoader(SecApiProperties secApiProperties, StringRedisTemplate redisTemplate, ObjectMapper objectMapper) {
        this.secApiProperties = secApiProperties;
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        String body = RestClient.builder()
                .defaultHeader("User-Agent", secApiProperties.userAgent())
                .build()
                .get()
                .uri(secApiProperties.tickerMapUrl())
                .retrieve()
                .body(String.class);
        if (body == null || body.isBlank()) {
            return;
        }
        JsonNode root = objectMapper.readTree(body);
        root.elements().forEachRemaining(node -> {
            String ticker = node.path("ticker").asText("").toUpperCase();
            String cik = String.format("%010d", node.path("cik_str").asLong(0));
            String title = node.path("title").asText("");
            if (!ticker.isBlank()) {
                redisTemplate.opsForValue().set("ticker:" + ticker, cik);
                redisTemplate.opsForValue().set("ticker:title:" + ticker, title);
            }
        });
    }
}
