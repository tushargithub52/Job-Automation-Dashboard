package com.jobdashboard.scraper.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "scraper")
public class ScraperProperties {

    private String boardSlug = "canonical";
    private String apiBaseUrl = "https://boards-api.greenhouse.io/v1/boards";
    private int jobLimit = 15;

    public String getBoardSlug() { return boardSlug; }
    public void setBoardSlug(String boardSlug) { this.boardSlug = boardSlug; }

    public String getApiBaseUrl() { return apiBaseUrl; }
    public void setApiBaseUrl(String apiBaseUrl) { this.apiBaseUrl = apiBaseUrl; }

    public int getJobLimit() { return jobLimit; }
    public void setJobLimit(int jobLimit) { this.jobLimit = jobLimit; }
}
