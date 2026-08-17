package com.jobdashboard.job.dto;

import com.jobdashboard.job.domain.ApplicationStatus;

import java.time.OffsetDateTime;

public class JobResponse {

    private Long id;
    private Long greenhouseJobId;
    private String jobTitle;
    private String company;
    private String location;
    private String jobDescription;
    private String jobUrl;
    private String applicationUrl;
    private String source;
    private ApplicationStatus status;
    private String screenshotPath;
    private String failureReason;
    private OffsetDateTime firstPublishedAt;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;

    public JobResponse() {}

    // Getters
    public Long getId() { return id; }
    public Long getGreenhouseJobId() { return greenhouseJobId; }
    public String getJobTitle() { return jobTitle; }
    public String getCompany() { return company; }
    public String getLocation() { return location; }
    public String getJobDescription() { return jobDescription; }
    public String getJobUrl() { return jobUrl; }
    public String getApplicationUrl() { return applicationUrl; }
    public String getSource() { return source; }
    public ApplicationStatus getStatus() { return status; }
    public String getScreenshotPath() { return screenshotPath; }
    public String getFailureReason() { return failureReason; }
    public OffsetDateTime getFirstPublishedAt() { return firstPublishedAt; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }

    // Setters
    public void setId(Long id) { this.id = id; }
    public void setGreenhouseJobId(Long v) { this.greenhouseJobId = v; }
    public void setJobTitle(String v) { this.jobTitle = v; }
    public void setCompany(String v) { this.company = v; }
    public void setLocation(String v) { this.location = v; }
    public void setJobDescription(String v) { this.jobDescription = v; }
    public void setJobUrl(String v) { this.jobUrl = v; }
    public void setApplicationUrl(String v) { this.applicationUrl = v; }
    public void setSource(String v) { this.source = v; }
    public void setStatus(ApplicationStatus v) { this.status = v; }
    public void setScreenshotPath(String v) { this.screenshotPath = v; }
    public void setFailureReason(String v) { this.failureReason = v; }
    public void setFirstPublishedAt(OffsetDateTime v) { this.firstPublishedAt = v; }
    public void setCreatedAt(OffsetDateTime v) { this.createdAt = v; }
    public void setUpdatedAt(OffsetDateTime v) { this.updatedAt = v; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private final JobResponse r = new JobResponse();

        public Builder id(Long v) { r.id = v; return this; }
        public Builder greenhouseJobId(Long v) { r.greenhouseJobId = v; return this; }
        public Builder jobTitle(String v) { r.jobTitle = v; return this; }
        public Builder company(String v) { r.company = v; return this; }
        public Builder location(String v) { r.location = v; return this; }
        public Builder jobDescription(String v) { r.jobDescription = v; return this; }
        public Builder jobUrl(String v) { r.jobUrl = v; return this; }
        public Builder applicationUrl(String v) { r.applicationUrl = v; return this; }
        public Builder source(String v) { r.source = v; return this; }
        public Builder status(ApplicationStatus v) { r.status = v; return this; }
        public Builder screenshotPath(String v) { r.screenshotPath = v; return this; }
        public Builder failureReason(String v) { r.failureReason = v; return this; }
        public Builder firstPublishedAt(OffsetDateTime v) { r.firstPublishedAt = v; return this; }
        public Builder createdAt(OffsetDateTime v) { r.createdAt = v; return this; }
        public Builder updatedAt(OffsetDateTime v) { r.updatedAt = v; return this; }

        public JobResponse build() { return r; }
    }
}
