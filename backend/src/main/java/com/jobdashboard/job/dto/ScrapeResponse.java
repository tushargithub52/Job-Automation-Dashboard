package com.jobdashboard.job.dto;

import java.util.List;

public class ScrapeResponse {

    private int newJobsFound;
    private int duplicatesSkipped;
    private String message;
    private List<JobResponse> newJobs;

    public ScrapeResponse() {}

    public int getNewJobsFound() { return newJobsFound; }
    public void setNewJobsFound(int v) { this.newJobsFound = v; }

    public int getDuplicatesSkipped() { return duplicatesSkipped; }
    public void setDuplicatesSkipped(int v) { this.duplicatesSkipped = v; }

    public String getMessage() { return message; }
    public void setMessage(String v) { this.message = v; }

    public List<JobResponse> getNewJobs() { return newJobs; }
    public void setNewJobs(List<JobResponse> v) { this.newJobs = v; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private final ScrapeResponse r = new ScrapeResponse();

        public Builder newJobsFound(int v) { r.newJobsFound = v; return this; }
        public Builder duplicatesSkipped(int v) { r.duplicatesSkipped = v; return this; }
        public Builder message(String v) { r.message = v; return this; }
        public Builder newJobs(List<JobResponse> v) { r.newJobs = v; return this; }

        public ScrapeResponse build() { return r; }
    }
}
