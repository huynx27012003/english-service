package com.example.englishservice.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
@Data
@Configuration
@ConfigurationProperties(prefix = "openai.api")
public class OpenAiApiProperties {
    private String url = "https://api.openai.com/v1";
    private String key;
    private String model = "gpt-4o-mini";
}

