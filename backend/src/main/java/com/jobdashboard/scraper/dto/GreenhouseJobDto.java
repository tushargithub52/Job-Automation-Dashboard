package com.jobdashboard.scraper.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * Raw DTO for a single job entry from the Greenhouse Jobs API.
 *
 * Location, Metadata, and ApiResponse are public static inner classes
 * because they are shapes that only exist as part of this API response.
 * Making them public static allows other packages (mapper, service) to
 * reference them without needing separate top-level files.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class GreenhouseJobDto {

    @JsonProperty("id")
    private Long id;

    @JsonProperty("title")
    private String title;

    @JsonProperty("company_name")
    private String companyName;

    @JsonProperty("absolute_url")
    private String absoluteUrl;

    @JsonProperty("location")
    private Location location;

    @JsonProperty("metadata")
    private List<Metadata> metadata;

    @JsonProperty("first_published")
    private String firstPublished;

    @JsonProperty("updated_at")
    private String updatedAt;

    @JsonProperty("requisition_id")
    private String requisitionId;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public String getAbsoluteUrl() { return absoluteUrl; }
    public void setAbsoluteUrl(String absoluteUrl) { this.absoluteUrl = absoluteUrl; }

    public Location getLocation() { return location; }
    public void setLocation(Location location) { this.location = location; }

    public List<Metadata> getMetadata() { return metadata; }
    public void setMetadata(List<Metadata> metadata) { this.metadata = metadata; }

    public String getFirstPublished() { return firstPublished; }
    public void setFirstPublished(String firstPublished) { this.firstPublished = firstPublished; }

    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }

    public String getRequisitionId() { return requisitionId; }
    public void setRequisitionId(String requisitionId) { this.requisitionId = requisitionId; }

    // -------------------------------------------------------------------------
    // Inner classes — public static so they are accessible from other packages
    // -------------------------------------------------------------------------

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Location {

        @JsonProperty("name")
        private String name;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Metadata {

        @JsonProperty("id")
        private Long id;

        @JsonProperty("name")
        private String name;

        /**
         * Value is Object because Greenhouse returns String, Boolean,
         * or List<String> depending on value_type. Callers cast as needed.
         */
        @JsonProperty("value")
        private Object value;

        @JsonProperty("value_type")
        private String valueType;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public Object getValue() { return value; }
        public void setValue(Object value) { this.value = value; }

        public String getValueType() { return valueType; }
        public void setValueType(String valueType) { this.valueType = valueType; }
    }

    /** Top-level API response wrapper: { "jobs": [...], "meta": { "total": 303 } } */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ApiResponse {

        @JsonProperty("jobs")
        private List<GreenhouseJobDto> jobs;

        public List<GreenhouseJobDto> getJobs() { return jobs; }
        public void setJobs(List<GreenhouseJobDto> jobs) { this.jobs = jobs; }
    }
}
