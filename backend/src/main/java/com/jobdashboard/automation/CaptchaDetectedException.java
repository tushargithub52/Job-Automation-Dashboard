package com.jobdashboard.automation;

/**
 * Thrown when a CAPTCHA or unsupported bot-protection challenge is detected
 * during the automation workflow.
 *
 * Per assignment requirements: do NOT bypass CAPTCHA.
 * Catching this exception should mark the job as FAILED with the reason recorded.
 */
public class CaptchaDetectedException extends RuntimeException {

    public CaptchaDetectedException(String message) {
        super(message);
    }
}
