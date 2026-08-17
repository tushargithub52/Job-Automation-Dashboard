package com.jobdashboard.job.domain;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.OffsetDateTime;

/**
 * Core domain entity representing a scraped job opening.
 * Maps to the 'jobs' table in PostgreSQL.
 */
@Entity
@Table(
    name = "jobs",
    uniqueConstraints = @UniqueConstraint(
        name = "uq_greenhouse_job_id",
        columnNames = "greenhouse_job_id"
    )
)
public class Job {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "greenhouse_job_id", nullable = false)
    private Long greenhouseJobId;

    @Column(name = "job_title", nullable = false)
    private String jobTitle;

    @Column(name = "company", nullable = false)
    private String company;

    @Column(name = "location")
    private String location;

    @Column(name = "job_description", columnDefinition = "TEXT")
    private String jobDescription;

    @Column(name = "job_url", nullable = false)
    private String jobUrl;

    @Column(name = "application_url", nullable = false)
    private String applicationUrl;

    @Column(name = "source", nullable = false)
    private String source;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ApplicationStatus status = ApplicationStatus.NOT_STARTED;

    @Column(name = "screenshot_path")
    private String screenshotPath;

    @Column(name = "failure_reason", columnDefinition = "TEXT")
    private String failureReason;

    @Column(name = "first_published_at")
    private OffsetDateTime firstPublishedAt;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;

    // JPA requires a no-arg constructor
    public Job() {}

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
    public void setGreenhouseJobId(Long greenhouseJobId) { this.greenhouseJobId = greenhouseJobId; }
    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }
    public void setCompany(String company) { this.company = company; }
    public void setLocation(String location) { this.location = location; }
    public void setJobDescription(String jobDescription) { this.jobDescription = jobDescription; }
    public void setJobUrl(String jobUrl) { this.jobUrl = jobUrl; }
    public void setApplicationUrl(String applicationUrl) { this.applicationUrl = applicationUrl; }
    public void setSource(String source) { this.source = source; }
    public void setStatus(ApplicationStatus status) { this.status = status; }
    public void setScreenshotPath(String screenshotPath) { this.screenshotPath = screenshotPath; }
    public void setFailureReason(String failureReason) { this.failureReason = failureReason; }
    public void setFirstPublishedAt(OffsetDateTime firstPublishedAt) { this.firstPublishedAt = firstPublishedAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }

    // Builder pattern — keeps construction clean at call sites
    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private final Job job = new Job();

        public Builder greenhouseJobId(Long v) { job.greenhouseJobId = v; return this; }
        public Builder jobTitle(String v) { job.jobTitle = v; return this; }
        public Builder company(String v) { job.company = v; return this; }
        public Builder location(String v) { job.location = v; return this; }
        public Builder jobDescription(String v) { job.jobDescription = v; return this; }
        public Builder jobUrl(String v) { job.jobUrl = v; return this; }
        public Builder applicationUrl(String v) { job.applicationUrl = v; return this; }
        public Builder source(String v) { job.source = v; return this; }
        public Builder status(ApplicationStatus v) { job.status = v; return this; }
        public Builder screenshotPath(String v) { job.screenshotPath = v; return this; }
        public Builder failureReason(String v) { job.failureReason = v; return this; }
        public Builder firstPublishedAt(OffsetDateTime v) { job.firstPublishedAt = v; return this; }

        public Job build() { return job; }
    }
}
