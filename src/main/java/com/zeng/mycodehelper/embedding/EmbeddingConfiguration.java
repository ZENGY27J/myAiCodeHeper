package com.zeng.mycodehelper.embedding;

import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.openai.OpenAiEmbeddingModel;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
@EnableConfigurationProperties(EmbeddingModelProperties.class)
public class EmbeddingConfiguration {

    @Bean
    public EmbeddingModel embeddingModel(EmbeddingModelProperties embeddingModelProperties) {
        return OpenAiEmbeddingModel.builder()
                .apiKey(embeddingModelProperties.apiKey())
                .baseUrl(embeddingModelProperties.baseUrl())
                .modelName(embeddingModelProperties.modelName())
//                .dimensions(embeddingModelProperties.dimensions())// 硅基流动 bge-m3 不支持降维
                .timeout(Duration.ofSeconds(embeddingModelProperties.timeoutSeconds()))
                .build();
    }
}
