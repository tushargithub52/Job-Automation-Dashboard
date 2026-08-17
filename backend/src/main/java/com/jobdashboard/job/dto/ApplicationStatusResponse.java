package com.jobdashboard.job.dto;

import com.jobdashboard.job.domain.ApplicationStatus;

import java.time.OffsetDateTime;

/**
 * Response for GET /api/applications/{jobId}/status
 */
public class ApplicationStatusResponse {

    private Long jobId;
    private String jobTitle;
    private ApplicationStatus status;
    private String screenshotPath;
    private String failureReason;
    private OffsetDateTime updatedAt;

    public ApplicationStatusResponse() {}

    public Long getJobId() { return jobId; }
    public void setJobId(Long jobId) { this.jobId = jobId; }

    public String getJobTitle() { return jobTitle; }
    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }

    public ApplicationStatus getStatus() { return status; }
    public void setStatus(ApplicationStatus status) { this.status = status; }

    public String getScreenshotPath() { return screenshotPath; }
    public void setScreenshotPath(String screenshotPath) { this.screenshotPath = screenshotPath; }

    public String getFailureReason() { return failureReason; }
    public void setFailureReason(String failureReason) { this.failureReason = failureReason; }

    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private final ApplicationStatusResponse r = new ApplicationStatusResponse();

        public Builder jobId(Long v) { r.jobId = v; return this; }
        public Builder jobTitle(String v) { r.jobTitle = v; return this; }
        public Builder status(ApplicationStatus v) { r.status = v; return this; }
        public Builder screenshotPath(String v) { r.screenshotPath = v; return this; }
        public Builder failureReason(String v) { r.failureReason = v; return this; }
        public Builder updatedAt(OffsetDateTime v) { r.updatedAt = v; return this; }

        public ApplicationStatusResponse build() { return r; }
    }
}
