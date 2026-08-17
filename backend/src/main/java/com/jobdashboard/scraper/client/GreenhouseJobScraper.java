package com.jobdashboard.scraper.client;

import com.jobdashboard.scraper.config.ScraperProperties;
import com.jobdashboard.scraper.dto.GreenhouseJobDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.util.List;

/**
 * Single responsibility: call the Greenhouse Jobs API and return raw DTOs.
 *
 * Knows nothing about the database, the Job entity, or any filtering logic.
 * Only fetches and deserializes the API response.
 */
@Component
public class GreenhouseJobScraper {

    private static final Logger log = LoggerFactory.getLogger(GreenhouseJobScraper.class);

    private final RestClient restClient;
    private final ScraperProperties properties;

    public GreenhouseJobScraper(RestClient restClient, ScraperProperties properties) {
        this.restClient = restClient;
        this.properties = properties;
    }

    /**
     * Fetches all jobs from the configured Greenhouse board.
     *
     * @return list of raw DTOs, never null
     * @throws RuntimeException wrapping the underlying HTTP failure
     */
    public List<GreenhouseJobDto> fetchJobs() {
        String url = buildUrl();
        log.info("Fetching jobs from Greenhouse API [url={}]", url);

        try {
            GreenhouseJobDto.ApiResponse response = restClient.get()
                    .uri(url)
                    .retrieve()
                    .body(GreenhouseJobDto.ApiResponse.class);

            if (response == null || response.getJobs() == null) {
                log.warn("Greenhouse API returned an empty response [board={}]",
                        properties.getBoardSlug());
                return List.of();
            }

            log.info("Greenhouse API returned {} jobs [board={}]",
                    response.getJobs().size(), properties.getBoardSlug());

            return response.getJobs();

        } catch (RestClientResponseException e) {
            // HTTP 4xx / 5xx — log status code + body for easier debugging
            log.error("Greenhouse API responded with HTTP {} [url={}] body: {}",
                    e.getStatusCode(), url, e.getResponseBodyAsString());
            throw new RuntimeException(
                    String.format("Greenhouse API error %s for url: %s", e.getStatusCode(), url), e);

        } catch (RestClientException e) {
            // Network / connection failures
            log.error("Greenhouse API request failed [url={}]: {}", url, e.getMessage());
            throw new RuntimeException(
                    "Failed to reach Greenhouse API: " + e.getMessage(), e);
        }
    }

    private String buildUrl() {
        return String.format("%s/%s/jobs",
                properties.getApiBaseUrl(),
                properties.getBoardSlug());
    }
}
