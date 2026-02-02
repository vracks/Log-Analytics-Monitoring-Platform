package com.lamp.metrics.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

import java.time.Duration;

@Configuration
public class PrometheusClientConfig {

    @Value("${prometheus.url}")
    private String prometheusUrl;

    @Value("${prometheus.connect-timeout:5000}")
    private int connectTimeout;

    @Value("${prometheus.read-timeout:30000}")
    private int readTimeout;

    @Bean
    public WebClient prometheusWebClient() {
        HttpClient httpClient = HttpClient.create()
                .responseTimeout(Duration.ofMillis(readTimeout));

        return WebClient.builder()
                .baseUrl(prometheusUrl)
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .build();
    }
}
