package com.lamp.gateway.config;

import com.lamp.gateway.filter.AuthenticationFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RouteConfig {

    @Value("${services.auth-service.url:http://localhost:8081}")
    private String authServiceUrl;

    @Value("${services.log-service.url:http://localhost:8082}")
    private String logServiceUrl;

    @Value("${services.metrics-service.url:http://localhost:8083}")
    private String metricsServiceUrl;

    @Value("${services.alert-service.url:http://localhost:8084}")
    private String alertServiceUrl;

    @Value("${services.tracing-service.url:http://localhost:8085}")
    private String tracingServiceUrl;

    @Value("${services.dashboard-service.url:http://localhost:8086}")
    private String dashboardServiceUrl;

    @Value("${services.ingestion-service.url:http://localhost:8087}")
    private String ingestionServiceUrl;

    @Value("${services.notification-service.url:http://localhost:8088}")
    private String notificationServiceUrl;

    private final AuthenticationFilter authenticationFilter;

    public RouteConfig(AuthenticationFilter authenticationFilter) {
        this.authenticationFilter = authenticationFilter;
    }

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                // Auth Service - Public routes (no auth required)
                .route("auth-service-public", r -> r
                        .path("/api/v1/auth/**")
                        .uri(authServiceUrl))

                // Auth Service - User routes (auth required)
                .route("auth-service-users", r -> r
                        .path("/api/v1/users/**")
                        .filters(f -> f.filter(authenticationFilter.apply(new AuthenticationFilter.Config())))
                        .uri(authServiceUrl))

                // Log Service
                .route("log-service", r -> r
                        .path("/api/v1/logs/**", "/api/v1/saved-searches/**")
                        .filters(f -> f.filter(authenticationFilter.apply(new AuthenticationFilter.Config())))
                        .uri(logServiceUrl))

                // Ingestion Service (may have separate auth)
                .route("ingestion-service", r -> r
                        .path("/api/v1/ingest/**")
                        .uri(ingestionServiceUrl))

                // Metrics Service
                .route("metrics-service", r -> r
                        .path("/api/v1/metrics/**")
                        .filters(f -> f.filter(authenticationFilter.apply(new AuthenticationFilter.Config())))
                        .uri(metricsServiceUrl))

                // Alert Service
                .route("alert-service", r -> r
                        .path("/api/v1/alerts/**")
                        .filters(f -> f.filter(authenticationFilter.apply(new AuthenticationFilter.Config())))
                        .uri(alertServiceUrl))

                // Notification Service
                .route("notification-service", r -> r
                        .path("/api/v1/notification-channels/**", "/api/v1/notifications/**")
                        .filters(f -> f.filter(authenticationFilter.apply(new AuthenticationFilter.Config())))
                        .uri(notificationServiceUrl))

                // Tracing Service
                .route("tracing-service", r -> r
                        .path("/api/v1/traces/**", "/api/v1/services/**")
                        .filters(f -> f.filter(authenticationFilter.apply(new AuthenticationFilter.Config())))
                        .uri(tracingServiceUrl))

                // Dashboard Service
                .route("dashboard-service", r -> r
                        .path("/api/v1/dashboards/**", "/api/v1/widgets/**")
                        .filters(f -> f.filter(authenticationFilter.apply(new AuthenticationFilter.Config())))
                        .uri(dashboardServiceUrl))

                .build();
    }
}
