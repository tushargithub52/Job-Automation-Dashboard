package com.jobdashboard.automation;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Configuration for the Playwright automation engine.
 * All values are overridable via application.properties with prefix "automation".
 */
@Component
@ConfigurationProperties(prefix = "automation")
public class AutomationProperties {

    /** Run browser in headless mode (true = no visible window) */
    private boolean headless = true;

    /** How long to wait for page navigation / element visibility (ms) */
    private int timeoutMs = 30000;

    /** Slow down Playwright actions by this many ms (useful for debugging) */
    private int slowMo = 0;

    /** Absolute path to the resume PDF file */
    private String resumePath = "../data/resume.pdf";

    /** Directory where screenshots are saved */
    private String screenshotsDir = "../screenshots";

    public boolean isHeadless() { return headless; }
    public void setHeadless(boolean headless) { this.headless = headless; }

    public int getTimeoutMs() { return timeoutMs; }
    public void setTimeoutMs(int timeoutMs) { this.timeoutMs = timeoutMs; }

    public int getSlowMo() { return slowMo; }
    public void setSlowMo(int slowMo) { this.slowMo = slowMo; }

    public String getResumePath() { return resumePath; }
    public void setResumePath(String resumePath) { this.resumePath = resumePath; }

    public String getScreenshotsDir() { return screenshotsDir; }
    public void setScreenshotsDir(String screenshotsDir) { this.screenshotsDir = screenshotsDir; }
}
