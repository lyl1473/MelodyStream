package com.melodystream.server.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Bean
    public RestClient neteaseRestClient() {
        return RestClient.builder()
                .baseUrl("http://localhost:4000")
                .build();
    }
}
