package edu.capstone.paymentservice;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class PaymentClientConfig {
    @Bean RestClient orderClient(@Value("${services.order.url:http://localhost:8085}") String url) {
        return RestClient.builder().baseUrl(url).build();
    }
}
