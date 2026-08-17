package com.jobdashboard.job.dto;

/**
 * Response for POST /api/applications/apply-all
 */
public class ApplyAllResponse {

    private int totalQueued;
    private int alreadyProcessed;
    private String message;

    public ApplyAllResponse() {}

    public int getTotalQueued() { return totalQueued; }
    public void setTotalQueued(int totalQueued) { this.totalQueued = totalQueued; }

    public int getAlreadyProcessed() { return alreadyProcessed; }
    public void setAlreadyProcessed(int alreadyProcessed) { this.alreadyProcessed = alreadyProcessed; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private final ApplyAllResponse r = new ApplyAllResponse();

        public Builder totalQueued(int v) { r.totalQueued = v; return this; }
        public Builder alreadyProcessed(int v) { r.alreadyProcessed = v; return this; }
        public Builder message(String v) { r.message = v; return this; }

        public ApplyAllResponse build() { return r; }
    }
}
