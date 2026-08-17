package com.jobdashboard.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

/**
 * Configures the RestClient bean used by the Greenhouse scraper.
 *
 * A single shared instance is sufficient — RestClient is thread-safe
 * and stateless. We set a default Accept header for JSON.
 */
@Configuration
public class RestClientConfig {

    @Bean
    public RestClient restClient() {
        return RestClient.builder()
                .defaultHeader("Accept", MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader("User-Agent", "JobAutomationDashboard/1.0")
                .build();
    }
}
