package com.zeng.mycodehelper.embedding;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "aicode.model.embedding")
public record EmbeddingModelProperties (
        String apiKey,
        String baseUrl,
        String modelName,
        Integer dimensions,
        Integer timeoutSeconds
){
}
