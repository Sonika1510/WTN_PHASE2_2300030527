package edu.capstone.orderservice;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class OrderClientConfig {
   @Bean
   RestClient productClient(@Value("${services.product.url:http://localhost:8083}") String url) {
      return RestClient.builder().baseUrl(url).build();
   }
}
