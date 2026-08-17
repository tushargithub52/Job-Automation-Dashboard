package com.jobdashboard.automation;

import com.microsoft.playwright.Page;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Captures and stores screenshots from Playwright pages.
 *
 * Naming convention: screenshots/job_{jobId}.png
 * Matches the assignment spec exactly. On retry, the new screenshot
 * overwrites the previous one. Browser cache is busted via the
 * ?t= query param on the frontend API call.
 */
@Component
public class ScreenshotService {

    private static final Logger log = LoggerFactory.getLogger(ScreenshotService.class);

    public String capture(Page page, Long jobId, String screenshotsDir) {
        // Resolve screenshots directory — handles relative paths
        File dir = new File(screenshotsDir);
        if (!dir.isAbsolute()) {
            dir = new File(System.getProperty("user.dir"), screenshotsDir);
        }
        if (!dir.exists() && !dir.mkdirs()) {
            throw new RuntimeException("Cannot create screenshots directory: " + dir.getAbsolutePath());
        }

        // Filename matches assignment spec: screenshots/job_{jobId}.png
        // On retry, the new screenshot overwrites the previous one — this is intentional.
        // Browser cache is busted via the ?t= query param on the frontend side.
        String filename = String.format("job_%d.png", jobId);
        Path screenshotPath = Paths.get(dir.getAbsolutePath(), filename);

        try {
            page.screenshot(new Page.ScreenshotOptions()
                    .setPath(screenshotPath)
                    .setFullPage(true));

            log.info("Screenshot saved: {}", screenshotPath);
            return screenshotPath.toString();

        } catch (Exception e) {
            log.error("Failed to capture screenshot for job [{}]: {}", jobId, e.getMessage());
            throw new RuntimeException("Screenshot capture failed: " + e.getMessage(), e);
        }
    }
}
