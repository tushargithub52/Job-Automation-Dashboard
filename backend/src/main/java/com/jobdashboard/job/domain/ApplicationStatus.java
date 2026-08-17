package com.jobdashboard.job.domain;

/**
 * Lifecycle states for the automated application workflow.
 * A job progresses through these states as automation runs.
 */
public enum ApplicationStatus {
    NOT_STARTED,
    PROCESSING,
    FORM_FILLED,
    READY_FOR_SUBMISSION,
    SCREENSHOT_CAPTURED,
    FAILED
}
