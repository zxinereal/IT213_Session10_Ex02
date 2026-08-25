package com.rikkeipay.config;

import io.opentelemetry.api.GlobalOpenTelemetry;
import io.opentelemetry.api.trace.Tracer;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(LangfuseProperties.class)
public class LangfuseConfig {
    @Bean
    Tracer rikkeiPayTracer(LangfuseProperties ignored) {
        // Exporter OTLP được Spring Boot cấu hình từ OTEL_* secrets; không log properties.
        return GlobalOpenTelemetry.getTracer("rikkeipay-transfer");
    }
}
