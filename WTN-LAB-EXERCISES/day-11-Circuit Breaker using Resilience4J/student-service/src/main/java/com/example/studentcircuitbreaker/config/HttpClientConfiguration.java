package com.example.studentcircuitbreaker.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class HttpClientConfiguration {
    @Bean
    RestClient courseServiceRestClient(RestClient.Builder builder,
            @Value("${course-service.base-url}") String baseUrl) {
        return builder.baseUrl(baseUrl).build();
    }
}
