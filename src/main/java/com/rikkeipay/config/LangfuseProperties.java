package com.rikkeipay.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "langfuse")
public record LangfuseProperties(String baseUrl, String publicKey, String secretKey) { }
