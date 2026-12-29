package edu.capstone.inventoryservice;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class InventoryClientConfig {
    @Bean
    RestClient productServiceClient(
            @Value("${services.product.url:http://localhost:8083}") String productServiceUrl) {
        return RestClient.builder().baseUrl(productServiceUrl).build();
    }
}
