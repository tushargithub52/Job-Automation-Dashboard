package com.jobdashboard.scraper.mapper;

import com.jobdashboard.job.domain.ApplicationStatus;
import com.jobdashboard.job.domain.Job;
import com.jobdashboard.scraper.dto.GreenhouseJobDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.DateTimeException;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;

/**
 * Single responsibility: translate a GreenhouseJobDto into a Job domain entity.
 *
 * No filter predicates, no business logic — only field mapping.
 * The application URL is taken directly from the DTO's absolute_url
 * with "/apply" appended, which is how Greenhouse application pages work.
 * If absolute_url is null, applicationUrl is set to null and the
 * calling service should handle that case.
 */
@Component
public class JobMapper {

    private static final Logger log = LoggerFactory.getLogger(JobMapper.class);

    private static final String SOURCE = "Canonical Greenhouse";
    private static final String META_DESCRIPTION = "One line job description";

    /**
     * Maps a raw Greenhouse DTO to a Job domain entity.
     *
     * Defaults:
     *  - status       → NOT_STARTED
     *  - screenshotPath  → null
     *  - failureReason   → null
     *  - location     → null when not available (not a placeholder string)
     *  - company      → taken from DTO only; never falls back to a constant
     */
    public Job toJob(GreenhouseJobDto dto) {
        Job job = new Job();

        job.setGreenhouseJobId(dto.getId());
        job.setJobTitle(dto.getTitle());
        job.setCompany(dto.getCompanyName());              // null if API doesn't return it
        job.setLocation(extractLocation(dto));             // null when not present
        job.setJobDescription(extractDescription(dto));
        job.setJobUrl(dto.getAbsoluteUrl());
        job.setApplicationUrl(buildApplicationUrl(dto));   // derived from absoluteUrl
        job.setSource(SOURCE);
        job.setStatus(ApplicationStatus.NOT_STARTED);
        job.setFirstPublishedAt(parseDate(dto.getFirstPublished()));

        return job;
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    /**
     * Returns the location name, or null if the location object or its name is absent.
     * The caller decides how to handle a null location.
     */
    private String extractLocation(GreenhouseJobDto dto) {
        if (dto.getLocation() == null) return null;
        return dto.getLocation().getName(); // may still be null
    }

    /**
     * Extracts the "One line job description" from metadata.
     * Returns null if not present — the API sometimes omits it.
     */
    private String extractDescription(GreenhouseJobDto dto) {
        if (dto.getMetadata() == null) return null;

        return dto.getMetadata().stream()
                .filter(m -> META_DESCRIPTION.equals(m.getName()))
                .map(GreenhouseJobDto.Metadata::getValue)
                .filter(v -> v != null)
                .map(Object::toString)
                .filter(s -> !s.isBlank())
                .findFirst()
                .orElse(null);
    }

    /**
     * Builds the application URL from the job's absolute_url.
     *
     * Greenhouse application pages follow the pattern:
     *   {absolute_url}#application
     * or simply the absolute_url itself when it already points to the apply page.
     *
     * We use absolute_url directly — it already points to the job page
     * where the "Apply" button lives. This avoids hardcoding board slugs.
     *
     * Returns null if absoluteUrl is null.
     */
    private String buildApplicationUrl(GreenhouseJobDto dto) {
        if (dto.getAbsoluteUrl() == null) return null;
        // Greenhouse application form is at the same URL — the page has an embedded form
        return dto.getAbsoluteUrl();
    }

    /**
     * Parses an ISO-8601 date string into OffsetDateTime.
     * Catches DateTimeParseException specifically — not a broad Exception catch.
     * Returns null if the string is blank or unparseable.
     */
    private OffsetDateTime parseDate(String dateStr) {
        if (dateStr == null || dateStr.isBlank()) return null;
        try {
            return OffsetDateTime.parse(dateStr);
        } catch (DateTimeParseException e) {
            log.warn("Could not parse date '{}': {}", dateStr, e.getMessage());
            return null;
        }
    }
}
