package com.jobdashboard.automation;

import com.jobdashboard.candidate.dto.CandidateProfile;
import com.jobdashboard.candidate.service.CandidateService;
import com.jobdashboard.job.domain.Job;
import com.jobdashboard.job.service.JobService;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Orchestrates the full Playwright automation workflow for a single job.
 *
 * Workflow per job:
 *   1.  Load candidate profile
 *   2.  Launch headless browser
 *   3.  Navigate to application URL
 *   4.  Check for CAPTCHA → bail if found
 *   5.  Fill all available form fields
 *   6.  Mark status FORM_FILLED
 *   7.  Detect the submit button → confirm we're at the final stage
 *   8.  Mark status READY_FOR_SUBMISSION
 *   9.  Capture full-page screenshot
 *   10. Mark status SCREENSHOT_CAPTURED
 *   11. STOP — do NOT click Submit
 *
 * Error handling:
 *   - CAPTCHA detected  → mark FAILED with reason, continue
 *   - Page timeout      → mark FAILED with reason, continue
 *   - Any other error   → mark FAILED with reason, continue
 *   - Browser is always closed in finally block
 */
@Service
public class AutomationService {

    private static final Logger log = LoggerFactory.getLogger(AutomationService.class);

    private final JobService jobService;
    private final CandidateService candidateService;
    private final GreenhouseFormFiller formFiller;
    private final ScreenshotService screenshotService;
    private final AutomationProperties properties;

    public AutomationService(JobService jobService,
                             CandidateService candidateService,
                             GreenhouseFormFiller formFiller,
                             ScreenshotService screenshotService,
                             AutomationProperties properties) {
        this.jobService = jobService;
        this.candidateService = candidateService;
        this.formFiller = formFiller;
        this.screenshotService = screenshotService;
        this.properties = properties;
    }

    /**
     * Runs the full automation workflow for a single job.
     * All exceptions are caught — a failure marks the job FAILED but does not propagate.
     *
     * @param job the job to automate (must be in PROCESSING state before calling)
     */
    public void automate(Job job) {
        log.info("Automation starting for job [{}] '{}' → {}",
                job.getId(), job.getJobTitle(), job.getApplicationUrl());

        if (job.getApplicationUrl() == null || job.getApplicationUrl().isBlank()) {
            jobService.markFailed(job.getId(), "No application URL available for this job");
            return;
        }

        CandidateProfile candidate = candidateService.getProfile();

        // Each job gets its own Playwright instance — fully isolated, no state leakage
        try (Playwright playwright = Playwright.create()) {
            runAutomation(playwright, job, candidate);
        } catch (Exception e) {
            // Catch errors from Playwright.create() itself
            log.error("Failed to initialise Playwright for job [{}]: {}",
                    job.getId(), e.getMessage());
            jobService.markFailed(job.getId(),
                    "Browser initialisation failed: " + e.getMessage());
        }
    }

    // -------------------------------------------------------------------------
    // Private — full workflow inside an open Playwright instance
    // -------------------------------------------------------------------------

    private void runAutomation(Playwright playwright, Job job, CandidateProfile candidate) {
        Browser browser = null;
        BrowserContext context = null;

        try {
            // Launch Chromium — most reliable for Greenhouse forms
            browser = playwright.chromium().launch(
                    new BrowserType.LaunchOptions()
                            .setHeadless(properties.isHeadless())
                            .setSlowMo(properties.getSlowMo())
            );

            context = browser.newContext(
                    new Browser.NewContextOptions()
                            .setViewportSize(1280, 900)
                            .setUserAgent(
                                    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) " +
                                    "AppleWebKit/537.36 (KHTML, like Gecko) " +
                                    "Chrome/124.0.0.0 Safari/537.36"
                            )
            );

            Page page = context.newPage();
            page.setDefaultTimeout(properties.getTimeoutMs());

            // --- Step 3: Navigate ---
            log.info("Navigating to: {}", job.getApplicationUrl());
            page.navigate(job.getApplicationUrl());
            page.waitForLoadState();

            // Wait for the form's basic fields to render
            page.waitForSelector("#first_name", new Page.WaitForSelectorOptions()
                    .setTimeout(properties.getTimeoutMs()));

            // Extra wait for React to finish rendering all custom question fields
            page.waitForTimeout(2000);
            log.info("Form fully rendered — starting automation");

            // --- Step 4: CAPTCHA check ---
            if (formFiller.isCaptchaPresent(page)) {
                throw new CaptchaDetectedException(
                        "CAPTCHA detected on " + job.getApplicationUrl());
            }

            // --- Step 5: Fill form ---
            String resumePath = resolveResumePath(properties.getResumePath());
            formFiller.fill(page, candidate, resumePath);

            // --- Step 6: Check for unfilled required fields ---
            // If required fields remain empty after our fill attempt, the form
            // cannot be submitted — mark as FAILED with specific field names.
            // This satisfies the assignment requirement:
            // "Required question that cannot be answered automatically"
            List<String> unfilledRequired = formFiller.findUnfilledRequiredFields(page);
            if (!unfilledRequired.isEmpty()) {
                String reason = "Manual intervention required — a few required field(s) " +
                        "could not be filled automatically";
                log.warn("Job [{}] manual intervention needed: {}", job.getId(), unfilledRequired);

                String screenshotPath = screenshotService.capture(
                        page, job.getId(), properties.getScreenshotsDir());
                jobService.markScreenshotCaptured(job.getId(), screenshotPath);
                jobService.markFailed(job.getId(), reason);
                return;
            }

            // --- Step 7: Mark FORM_FILLED ---
            jobService.markFormFilled(job.getId());

            // --- Step 8: Detect final submit stage ---
            if (!formFiller.isOnSubmitPage(page)) {
                log.warn("Submit button not found for job [{}] — taking screenshot anyway",
                        job.getId());
            }

            // --- Step 9: Mark READY_FOR_SUBMISSION ---
            jobService.markReadyForSubmission(job.getId());
            log.info("Job [{}] is at final review stage — capturing screenshot", job.getId());

            // --- Step 10: Capture screenshot ---
            String screenshotPath = screenshotService.capture(
                    page, job.getId(), properties.getScreenshotsDir());

            // --- Step 11: Mark SCREENSHOT_CAPTURED ---
            jobService.markScreenshotCaptured(job.getId(), screenshotPath);

            // --- Step 12: STOP — do NOT click submit ---
            log.info("Automation complete for job [{}] — stopped before submission", job.getId());

        } catch (CaptchaDetectedException e) {
            log.warn("CAPTCHA detected for job [{}]: {}", job.getId(), e.getMessage());
            jobService.markFailed(job.getId(),
                    "CAPTCHA detected — manual intervention required");

        } catch (com.microsoft.playwright.TimeoutError e) {
            log.error("Page timeout for job [{}]: {}", job.getId(), e.getMessage());
            jobService.markFailed(job.getId(),
                    "Page timed out: " + e.getMessage());

        } catch (com.microsoft.playwright.PlaywrightException e) {
            log.error("Browser error for job [{}]: {}", job.getId(), e.getMessage());
            jobService.markFailed(job.getId(),
                    "Browser error: " + e.getMessage());

        } catch (Exception e) {
            log.error("Unexpected error for job [{}]: {}", job.getId(), e.getMessage(), e);
            jobService.markFailed(job.getId(),
                    "Unexpected error: " + e.getMessage());

        } finally {
            // Always clean up browser resources regardless of outcome
            if (context != null) {
                try { context.close(); } catch (Exception ignored) {}
            }
            if (browser != null) {
                try { browser.close(); } catch (Exception ignored) {}
            }
        }
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private String resolveResumePath(String configuredPath) {
        java.io.File file = new java.io.File(configuredPath);
        if (!file.isAbsolute()) {
            // Resolve relative to the working directory (project root when running jar)
            file = new java.io.File(System.getProperty("user.dir"), configuredPath);
        }
        if (!file.exists()) {
            log.warn("Resume file not found at: {} — upload may fail", file.getAbsolutePath());
        }
        return file.getAbsolutePath();
    }
}
