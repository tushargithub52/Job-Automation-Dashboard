package com.jobdashboard.job.service;

import com.jobdashboard.job.domain.ApplicationStatus;
import com.jobdashboard.job.domain.Job;
import com.jobdashboard.job.repository.JobRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Central service for reading and mutating Job state.
 *
 * Used by:
 *  - ApplicationController (status updates triggered by API calls)
 *  - AutomationService     (status updates driven by Playwright automation)
 *
 * All status transitions go through this class so the progression
 * logic is in one place and easy to reason about.
 */
@Service
public class JobService {

    private static final Logger log = LoggerFactory.getLogger(JobService.class);

    private final JobRepository jobRepository;

    public JobService(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    // -------------------------------------------------------------------------
    // Reads
    // -------------------------------------------------------------------------

    public Optional<Job> findById(Long id) {
        return jobRepository.findById(id);
    }

    public List<Job> findAll() {
        return jobRepository.findAll();
    }

    public List<Job> findByStatus(ApplicationStatus status) {
        return jobRepository.findByStatus(status);
    }

    /**
     * Returns all jobs eligible for "Apply to All" —
     * i.e. those not yet started or previously failed.
     */
    public List<Job> findPendingJobs() {
        return jobRepository.findByStatusIn(
                List.of(ApplicationStatus.NOT_STARTED, ApplicationStatus.FAILED)
        );
    }

    // -------------------------------------------------------------------------
    // Status transitions
    // -------------------------------------------------------------------------

    @Transactional
    public Job markProcessing(Long jobId) {
        return updateStatus(jobId, ApplicationStatus.PROCESSING, null);
    }

    @Transactional
    public Job markFormFilled(Long jobId) {
        return updateStatus(jobId, ApplicationStatus.FORM_FILLED, null);
    }

    @Transactional
    public Job markReadyForSubmission(Long jobId) {
        return updateStatus(jobId, ApplicationStatus.READY_FOR_SUBMISSION, null);
    }

    @Transactional
    public Job markScreenshotCaptured(Long jobId, String screenshotPath) {
        Job job = getJobOrThrow(jobId);
        job.setStatus(ApplicationStatus.SCREENSHOT_CAPTURED);
        job.setScreenshotPath(screenshotPath);
        job.setFailureReason(null);
        Job saved = jobRepository.save(job);
        log.info("Job [{}] status → SCREENSHOT_CAPTURED, path='{}'", jobId, screenshotPath);
        return saved;
    }

    @Transactional
    public Job markFailed(Long jobId, String reason) {
        Job job = getJobOrThrow(jobId);
        job.setStatus(ApplicationStatus.FAILED);
        job.setFailureReason(reason);
        Job saved = jobRepository.save(job);
        log.warn("Job [{}] status → FAILED, reason='{}'", jobId, reason);
        return saved;
    }

    @Transactional
    public Job resetToNotStarted(Long jobId) {
        Job job = getJobOrThrow(jobId);
        job.setStatus(ApplicationStatus.NOT_STARTED);
        job.setFailureReason(null);
        job.setScreenshotPath(null);
        return jobRepository.save(job);
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    private Job updateStatus(Long jobId, ApplicationStatus status, String failureReason) {
        Job job = getJobOrThrow(jobId);
        job.setStatus(status);
        job.setFailureReason(failureReason);
        Job saved = jobRepository.save(job);
        log.info("Job [{}] '{}' status → {}", jobId, job.getJobTitle(), status);
        return saved;
    }

    private Job getJobOrThrow(Long jobId) {
        return jobRepository.findById(jobId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Job not found with id: " + jobId));
    }
}
