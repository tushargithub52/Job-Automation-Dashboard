package com.jobdashboard.job.controller;

import com.jobdashboard.automation.AutomationService;
import com.jobdashboard.job.domain.ApplicationStatus;
import com.jobdashboard.job.domain.Job;
import com.jobdashboard.job.dto.ApplicationStatusResponse;
import com.jobdashboard.job.dto.ApplyAllResponse;
import com.jobdashboard.job.dto.JobResponse;
import com.jobdashboard.job.mapper.JobResponseMapper;
import com.jobdashboard.job.service.JobService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.util.List;

/**
 * Handles all automation-related API endpoints.
 *
 * Endpoints:
 *   POST /api/applications/{jobId}/apply          → trigger automation for one job
 *   POST /api/applications/apply-all              → trigger automation for all pending jobs
 *   GET  /api/applications/{jobId}/status         → get current automation status
 *   GET  /api/applications/{jobId}/screenshot     → serve captured screenshot
 */
@RestController
@RequestMapping("/api/applications")
@CrossOrigin(origins = "*")
public class ApplicationController {

    private static final Logger log = LoggerFactory.getLogger(ApplicationController.class);

    private final JobService jobService;
    private final AutomationService automationService;
    private final JobResponseMapper jobResponseMapper;

    @Value("${screenshots.storage-path:../screenshots}")
    private String screenshotsPath;

    public ApplicationController(JobService jobService,
                                  AutomationService automationService,
                                  JobResponseMapper jobResponseMapper) {
        this.jobService = jobService;
        this.automationService = automationService;
        this.jobResponseMapper = jobResponseMapper;
    }

    // -------------------------------------------------------------------------
    // POST /api/applications/{jobId}/apply
    // -------------------------------------------------------------------------

    /**
     * Triggers the automation workflow for a single job.
     *
     * Guards:
     *  - 404 if job not found
     *  - 409 if already processing or successfully completed
     *
     * The automation runs synchronously for now.
     * When Playwright is integrated, this will move to an async executor.
     */
    @PostMapping("/{jobId}/apply")
    public ResponseEntity<JobResponse> applyToJob(@PathVariable Long jobId) {
        log.info("Apply requested for job [{}]", jobId);

        Job job = jobService.findById(jobId)
                .orElseThrow(() -> new IllegalArgumentException("Job not found: " + jobId));

        // Guard: don't re-run if already in progress
        if (job.getStatus() == ApplicationStatus.PROCESSING) {
            log.warn("Job [{}] is already PROCESSING — skipping duplicate request", jobId);
            return ResponseEntity.status(409)
                    .body(jobResponseMapper.toResponse(job));
        }

        // On retry (FAILED or SCREENSHOT_CAPTURED): clear previous screenshot
        // and reset state so the new run starts fresh
        if (job.getStatus() == ApplicationStatus.FAILED
                || job.getStatus() == ApplicationStatus.SCREENSHOT_CAPTURED) {
            log.info("Job [{}] retrying — clearing previous screenshot and status", jobId);
            jobService.resetToNotStarted(jobId);
        }

        // Mark processing before handing off to automation
        jobService.markProcessing(jobId);

        // Reload job after status reset so automation has fresh state
        job = jobService.findById(jobId)
                .orElseThrow(() -> new IllegalArgumentException("Job not found: " + jobId));

        automationService.automate(job);

        // Reload to get the latest status after automation ran
        Job updated = jobService.findById(jobId)
                .orElseThrow(() -> new IllegalArgumentException("Job not found after automation: " + jobId));

        return ResponseEntity.ok(jobResponseMapper.toResponse(updated));
    }

    // -------------------------------------------------------------------------
    // POST /api/applications/apply-all
    // -------------------------------------------------------------------------

    /**
     * Triggers automation for all jobs in NOT_STARTED or FAILED state.
     *
     * Processes jobs sequentially — one at a time.
     * A single job failure does NOT stop the rest of the queue.
     */
    @PostMapping("/apply-all")
    public ResponseEntity<ApplyAllResponse> applyToAll() {
        log.info("Apply-All triggered");

        List<Job> pending = jobService.findPendingJobs();
        int alreadyProcessed = (int) jobService.findAll().stream()
                .filter(j -> j.getStatus() != ApplicationStatus.NOT_STARTED
                        && j.getStatus() != ApplicationStatus.FAILED)
                .count();

        log.info("Apply-All: {} pending jobs, {} already processed",
                pending.size(), alreadyProcessed);

        // Process each job sequentially — one failure doesn't stop the queue
        for (Job job : pending) {
            try {
                log.info("Apply-All: processing job [{}] '{}'", job.getId(), job.getJobTitle());
                jobService.markProcessing(job.getId());
                automationService.automate(job);
            } catch (Exception e) {
                // Record the failure and continue with the next job
                log.error("Apply-All: job [{}] failed with exception: {}",
                        job.getId(), e.getMessage());
                jobService.markFailed(job.getId(),
                        "Unexpected error during automation: " + e.getMessage());
            }
        }

        ApplyAllResponse response = ApplyAllResponse.builder()
                .totalQueued(pending.size())
                .alreadyProcessed(alreadyProcessed)
                .message(pending.isEmpty()
                        ? "No pending jobs to process."
                        : String.format("Queued %d jobs for automation.", pending.size()))
                .build();

        return ResponseEntity.ok(response);
    }

    // -------------------------------------------------------------------------
    // GET /api/applications/{jobId}/status
    // -------------------------------------------------------------------------

    /**
     * Returns the current automation status for a single job.
     */
    @GetMapping("/{jobId}/status")
    public ResponseEntity<ApplicationStatusResponse> getStatus(@PathVariable Long jobId) {
        Job job = jobService.findById(jobId)
                .orElseThrow(() -> new IllegalArgumentException("Job not found: " + jobId));

        ApplicationStatusResponse response = ApplicationStatusResponse.builder()
                .jobId(job.getId())
                .jobTitle(job.getJobTitle())
                .status(job.getStatus())
                .screenshotPath(job.getScreenshotPath())
                .failureReason(job.getFailureReason())
                .updatedAt(job.getUpdatedAt())
                .build();

        return ResponseEntity.ok(response);
    }

    // -------------------------------------------------------------------------
    // GET /api/applications/{jobId}/screenshot
    // -------------------------------------------------------------------------

    /**
     * Serves the captured screenshot for a job.
     *
     * Returns 404 if the job has no screenshot, or the file doesn't exist on disk.
     * Screenshots are stored as PNG files in the configured screenshots directory.
     */
    @GetMapping("/{jobId}/screenshot")
    public ResponseEntity<Resource> getScreenshot(@PathVariable Long jobId) {
        Job job = jobService.findById(jobId)
                .orElseThrow(() -> new IllegalArgumentException("Job not found: " + jobId));

        if (job.getScreenshotPath() == null || job.getScreenshotPath().isBlank()) {
            log.debug("No screenshot recorded for job [{}]", jobId);
            return ResponseEntity.notFound().build();
        }

        File screenshotFile = new File(job.getScreenshotPath());
        if (!screenshotFile.exists()) {
            log.warn("Screenshot path recorded but file missing: {}", job.getScreenshotPath());
            return ResponseEntity.notFound().build();
        }

        Resource resource = new FileSystemResource(screenshotFile);
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_PNG)
                .body(resource);
    }
}
