package com.lamp.tracing.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class JaegerClientConfig {

    @Value("${jaeger.query-url:http://localhost:16686}")
    private String jaegerQueryUrl;

    @Bean
    public WebClient jaegerWebClient() {
        return WebClient.builder()
                .baseUrl(jaegerQueryUrl)
                .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(10 * 1024 * 1024))
                .build();
    }
}
