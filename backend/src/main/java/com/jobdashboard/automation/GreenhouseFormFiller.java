package com.jobdashboard.automation;

import com.jobdashboard.candidate.dto.CandidateProfile;
import com.microsoft.playwright.ElementHandle;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.util.List;

/**
 * Fills a Canonical Greenhouse application form.
 *
 * The DOM structure (confirmed from live inspection):
 *
 * Greenhouse uses React-Select for ALL dropdowns. Structure per field:
 *
 *   <div class="select__container select__container--outside-label">
 *     <label id="degree--0-label" for="degree--0">Degree</label>
 *     <div class="select-shell remix-css-...-container">        ← React-Select root
 *       <div class="select__control...">                        ← CLICK to open
 *         <div class="select__value-container">
 *           <div class="select__placeholder">Select...</div>
 *           <div class="select__input-container">
 *             <input class="select__input" role="combobox"/>    ← TYPE to search
 *           </div>
 *         </div>
 *       </div>
 *     </div>
 *   </div>
 *
 * Correct interaction sequence:
 *   1. Click div.select__control inside the container for that label
 *   2. Type the search term into input.select__input (now visible)
 *   3. Wait for div.select__option to appear in the menu
 *   4. Click the matching option
 */
@Component
public class GreenhouseFormFiller {

    private static final Logger log = LoggerFactory.getLogger(GreenhouseFormFiller.class);

    // -------------------------------------------------------------------------
    // Public entry point
    // -------------------------------------------------------------------------

    public void fill(Page page, CandidateProfile candidate, String resumePath) {
        log.info("Starting form fill on: {}", page.url());

        if (isCaptchaPresent(page)) {
            throw new CaptchaDetectedException("CAPTCHA detected on: " + page.url());
        }

        fillStandardFields(page, candidate);
        uploadResume(page, resumePath);

        // Scroll to bottom to trigger lazy-load of custom question fields,
        // then scroll back to top before filling
        page.evaluate("window.scrollTo(0, document.body.scrollHeight)");
        page.waitForTimeout(1500);
        page.evaluate("window.scrollTo(0, 0)");
        page.waitForTimeout(500);

        fillEducationSection(page);
        fillCustomQuestions(page, candidate);

        log.info("Form fill complete");
    }

    // -------------------------------------------------------------------------
    // Standard fields — native inputs with fixed IDs
    // -------------------------------------------------------------------------

    private void fillStandardFields(Page page, CandidateProfile candidate) {
        fillById(page, "first_name", candidate.getFirstName());
        fillById(page, "last_name",  candidate.getLastName());
        fillById(page, "email",      candidate.getEmail());
        fillById(page, "phone",      candidate.getPhone());
        fillByLabel(page, "LinkedIn Profile", candidate.getLinkedin());
        fillByLabel(page, "Website",          candidate.getGithub());
    }

    // -------------------------------------------------------------------------
    // Resume upload
    // -------------------------------------------------------------------------

    private void uploadResume(Page page, String resumePath) {
        try {
            // Resolve path relative to project root (one level up from backend/)
            java.io.File file = new java.io.File(resumePath);
            if (!file.isAbsolute()) {
                // Try relative to working directory first
                file = new java.io.File(System.getProperty("user.dir"), resumePath);
                if (!file.exists()) {
                    // Try one level up (project root) — handles running from backend/
                    file = new java.io.File(System.getProperty("user.dir"))
                            .getParentFile();
                    file = new java.io.File(file, "data/resume.pdf");
                }
            }

            if (!file.exists()) {
                log.warn("Resume file not found at: {} — skipping upload", file.getAbsolutePath());
                return;
            }

            Path path = file.toPath().toAbsolutePath();
            page.locator("input[type='file']").first().setInputFiles(path);
            page.waitForTimeout(1500);
            log.info("Resume uploaded: {}", path);
        } catch (Exception e) {
            log.warn("Resume upload failed: {}", e.getMessage());
        }
    }

    // -------------------------------------------------------------------------
    // Education section — three React-Select dropdowns
    // Labels: "School", "Degree", "Discipline"
    // -------------------------------------------------------------------------

    private void fillEducationSection(Page page) {
        reactSelectByLabel(page, "School",     "Other");
        reactSelectByLabel(page, "Degree",     "Bachelor");
        reactSelectByLabel(page, "Discipline", "Computer Science");
        reactSelectByLabel(page, "How did you perform in mathematics at high school?", "Top 10% at school");
        reactSelectByLabel(page, "How did you perform in your native language at high school?", "Top 10% at school");
    }

    // -------------------------------------------------------------------------
    // Canonical custom questions
    // -------------------------------------------------------------------------

    private void fillCustomQuestions(Page page, CandidateProfile candidate) {

        // --- Free-text fields ---
        fillByLabel(page, "Which key open source technologies",
                buildSkillsString(candidate));

        fillByLabel(page, "Describe your hands-on experience with OpenStack",
                "I have familiarity with Linux, containers (Docker/LXD), " +
                "and basic cloud infrastructure concepts.");

        fillByLabel(page, "Describe your customer-facing experience",
                "I have communicated technical concepts clearly in written " +
                "and verbal formats within team and academic projects.");

        fillByLabel(page, "Please share your rationale",
                "I consistently performed above average in both mathematics " +
                "and my native language throughout high school.");

        fillByLabel(page, "What was your bachelor",
                "B.E. Computer Science — GPA 8.5/10 (First Class Honours)");

        // Additional Canonical job-specific text questions
        fillByLabel(page, "Please outline your experience building",
                "I have worked with Docker and LXD containers for local development " +
                "and have experience with container image builds and management.");

        fillByLabel(page, "Please outline your practical experience with Python",
                "I have used Python for scripting, REST API development, and " +
                "data processing tasks in academic and personal projects.");

        fillByLabel(page, "Describe your exposure to CI/CD",
                "I am familiar with Git-based workflows and understand CI/CD " +
                "pipeline concepts including build, test, and deploy automation.");

        fillByLabel(page, "Describe your experience with Kubernetes",
                "I have basic familiarity with Kubernetes concepts including " +
                "pods, deployments, and services through coursework and labs.");

        fillByLabel(page, "Describe your experience with cloud",
                "I have worked with cloud infrastructure concepts including " +
                "virtual machines, storage, and networking fundamentals.");

        fillByLabel(page, "What interests you about this role",
                "I am passionate about open source software and the opportunity " +
                "to contribute to Ubuntu and Canonical's mission.");

        fillByLabel(page, "What interests you about Canonical",
                "Canonical's leadership in open source, Ubuntu, and " +
                "distributed-first culture aligns with my professional goals.");

        fillByLabel(page, "Describe your experience with Linux",
                "I have hands-on experience with Linux including Ubuntu, " +
                "command line tools, package management, and system administration basics.");

        fillByLabel(page, "Describe your experience with Go",
                "I have basic familiarity with Golang through personal projects " +
                "and understand its concurrency model and standard library.");

        fillByLabel(page, "Describe your experience with C",
                "I have experience with C and C++ through academic coursework " +
                "covering data structures, algorithms, and systems programming.");

        fillByLabel(page, "Please describe your experience",
                "I have solid foundational experience in software development " +
                "with proficiency in multiple programming languages and tools.");

        // --- React-Select dropdowns ---
        reactSelectByLabel(page, "During this application process I agree",   "Yes");
        reactSelectByLabel(page, "How did you perform in mathematics",        "Above average");
        reactSelectByLabel(page, "How did you perform in your native language","Above average");
        reactSelectByLabel(page, "Are you willing and able to commit",        "Yes");
        reactSelectByLabel(page, "Will you be able to work in our",           "Yes");
        reactSelectByLabel(page, "Please confirm that you have read",         "Yes");
        reactSelectByLabel(page, "In which country do you currently work",    "India");
        reactSelectByLabel(page, "how many companies have you worked for",    "1");

        // Voluntary demographic fields
        reactSelectByLabel(page, "Which gender do you identify as",           "Prefer not to say");
        reactSelectByLabel(page, "Please indicate your nationality",          "Prefer not to say");
        reactSelectByLabel(page, "Please indicate your race or ethnicity",    "Prefer not to say");
    }

    // -------------------------------------------------------------------------
    // React-Select interaction
    // -------------------------------------------------------------------------

    /**
     * Selects an option in a React-Select dropdown by its label text.
     *
     * Algorithm:
     *  1. Find the label element whose text contains labelText
     *  2. Navigate to the sibling React-Select control (div.select__control)
     *  3. Click the control to open the dropdown
     *  4. Type optionText into the search input (input.select__input)
     *  5. Wait for options to appear (div[class*="select__option"])
     *  6. Click the first matching option
     */
    private void reactSelectByLabel(Page page, String labelText, String optionText) {
        try {
            Locator container = page.locator(
                String.format(
                    "xpath=//label[contains(normalize-space(.),'%s')]" +
                    "/ancestor::div[contains(@class,'select__container')]",
                    labelText
                )
            ).first();

            if (container.count() == 0) {
                log.warn("reactSelect: container NOT FOUND for label '{}'", labelText);
                return;
            }

            Locator control = container.locator("div[class*='select__control']").first();
            if (control.count() == 0) {
                log.warn("reactSelect: control NOT FOUND for label '{}'", labelText);
                return;
            }

            // Scroll the control into view before clicking
            control.scrollIntoViewIfNeeded();
            page.waitForTimeout(200);
            control.click();
            page.waitForTimeout(500);

            // Check if dropdown menu opened
            Locator menu = page.locator("div[class*='select__menu']").first();
            if (menu.count() == 0 || !menu.isVisible()) {
                log.warn("reactSelect: menu did NOT open for label '{}' — retrying click", labelText);
                control.click();
                page.waitForTimeout(500);
            }

            // Type the search term using pressSequentially — this triggers React's
            // onChange event. fill() sets value directly and React-Select ignores it.
            Locator searchInput = container.locator("input[class*='select__input']").first();
            if (searchInput.count() > 0) {
                searchInput.pressSequentially(optionText,
                        new Locator.PressSequentiallyOptions().setDelay(60));
                page.waitForTimeout(600);
            }

            // Log all visible options for debugging
            List<String> visibleOptions = page.locator("div[class*='select__option']")
                    .allTextContents();
            log.debug("reactSelect ['{}'] — visible options: {}", labelText, visibleOptions);

            // Find the matching option
            Locator option = page.locator(
                String.format("div[class*='select__option']:has-text('%s')", optionText)
            ).first();

            if (option.count() > 0 && option.isVisible()) {
                option.click();
                log.debug("reactSelect ['{}'] = '{}' ✓", labelText, optionText);
            } else {
                // No exact match — try picking first non-disabled option
                Locator firstOption = page.locator(
                    "div[class*='select__option']:not([class*='select__option--is-disabled'])"
                ).first();
                if (firstOption.count() > 0 && firstOption.isVisible()) {
                    String picked = firstOption.textContent();
                    firstOption.click();
                    log.warn("reactSelect ['{}'] — exact '{}' not found, picked first: '{}'",
                            labelText, optionText, picked);
                } else {
                    page.keyboard().press("Escape");
                    log.warn("reactSelect ['{}'] = '{}' — NO OPTIONS visible, closed dropdown",
                            labelText, optionText);
                }
            }

        } catch (Exception e) {
            log.warn("reactSelect ['{}'] failed: {}", labelText, e.getMessage());
            try { page.keyboard().press("Escape"); } catch (Exception ignored) {}
        }
    }

    // -------------------------------------------------------------------------
    // CAPTCHA detection
    // -------------------------------------------------------------------------

    public boolean isCaptchaPresent(Page page) {
        try {
            List<ElementHandle> iframes = page.querySelectorAll(
                    "iframe[src*='recaptcha/api2/bframe'], " +
                    "iframe[src*='hcaptcha.com/captcha']"
            );
            for (ElementHandle el : iframes) {
                if (Boolean.TRUE.equals(el.isVisible())) {
                    log.warn("Visible CAPTCHA detected on: {}", page.url());
                    return true;
                }
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isOnSubmitPage(Page page) {
        try {
            return page.locator(
                    "input[type='submit'][value*='Submit'], " +
                    "button:has-text('Submit application'), " +
                    "input[value='Submit application']"
            ).count() > 0;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Scans the page for required fields that are still empty after the fill attempt.
     *
     * Greenhouse marks required fields in two ways:
     *  1. Native inputs/textareas with [required] or [aria-required="true"]
     *  2. React-Select containers where the placeholder still shows "Select..."
     *     (meaning no option was chosen) and the field is marked required
     *
     * Returns a list of human-readable field names for use in the failure reason.
     * An empty list means all required fields were filled — automation can proceed.
     */
    public List<String> findUnfilledRequiredFields(Page page) {
        List<String> unfilled = new java.util.ArrayList<>();

        try {
            // --- Check 1: Native required inputs/textareas that are empty ---
            // IMPORTANT: Greenhouse uses React controlled inputs. The DOM .value
            // property may read empty even when the field visually shows content.
            // We check both .value AND the visible text/placeholder to avoid
            // false positives on standard fields (first_name, last_name, email etc.)
            @SuppressWarnings("unchecked")
            List<String> emptyNativeFields = (List<String>) page.evaluate(
                "() => {" +
                "  const SKIP_IDS = ['first_name','last_name','email','phone','resume','website','linkedin_profile'];" +
                "  const fields = document.querySelectorAll(" +
                "    'input[required]:not([type=\"file\"]):not([type=\"hidden\"])," +
                "     textarea[required]," +
                "     input[aria-required=\"true\"]:not([type=\"file\"]):not([type=\"hidden\"])," +
                "     textarea[aria-required=\"true\"]'" +
                "  );" +
                "  const empty = [];" +
                "  fields.forEach(f => {" +
                "    if (SKIP_IDS.includes(f.id) || SKIP_IDS.includes(f.name)) return;" +
                // Skip select__input — those are React-Select search inputs, not real fields
                "    if (f.className && f.className.includes('select__input')) return;" +
                "    if (!f.value || f.value.trim() === '') {" +
                "      const label = document.querySelector('label[for=\"' + f.id + '\"]');" +
                "      let name = label ? label.textContent.trim() : (f.placeholder || f.name || '');" +
                "      name = name.replace(/\\*+$/, '').trim();" +
                "      const firstSentence = name.split('.')[0].trim();" +
                "      name = firstSentence.length > 0 ? firstSentence : name;" +
                "      if (name.length > 60) name = name.substring(0, 57) + '...';" +
                "      if (name && name.length > 2) empty.push(name);" +
                "    }" +
                "  });" +
                "  return empty;" +
                "}"
            );
            if (emptyNativeFields != null) {
                unfilled.addAll(emptyNativeFields);
            }

            // --- Check 2: React-Select dropdowns still showing placeholder ---
            @SuppressWarnings("unchecked")
            List<String> emptyReactSelects = (List<String>) page.evaluate(
                "() => {" +
                "  const empty = [];" +
                "  const containers = document.querySelectorAll('div.select__container');" +
                "  containers.forEach(container => {" +
                "    const placeholder = container.querySelector('div[class*=\"select__placeholder\"]');" +
                "    if (!placeholder) return;" +
                "    const control = container.querySelector('div[class*=\"select__control\"]');" +
                "    if (!control) return;" +
                "    const isRequired = control.getAttribute('aria-required') === 'true'" +
                "      || container.closest('[data-required]') !== null;" +
                "    if (!isRequired) return;" +
                "    const label = container.querySelector('label');" +
                "    if (!label) return;" +
                "    let name = label.textContent.trim().replace(/\\*+$/, '').trim();" +
                "    const firstSentence = name.split('.')[0].trim();" +
                "    name = firstSentence.length > 0 ? firstSentence : name;" +
                "    if (name.length > 60) name = name.substring(0, 57) + '...';" +
                "    if (name && name.length > 2) empty.push(name);" +
                "  });" +
                "  return empty;" +
                "}"
            );
            if (emptyReactSelects != null) {
                unfilled.addAll(emptyReactSelects);
            }

        } catch (Exception e) {
            log.warn("findUnfilledRequiredFields failed: {}", e.getMessage());
        }

        if (!unfilled.isEmpty()) {
            log.warn("Unfilled required fields: {}", unfilled);
        } else {
            log.info("All required fields appear filled");
        }

        return unfilled;
    }

    // -------------------------------------------------------------------------
    // Basic field helpers
    // -------------------------------------------------------------------------

    private void fillById(Page page, String id, String value) {
        if (value == null || value.isBlank()) return;
        try {
            Locator field = page.locator("#" + id);
            if (field.count() > 0 && field.isVisible()) {
                field.fill(value);
                log.debug("fillById [#{}]", id);
            }
        } catch (Exception e) {
            log.warn("fillById [#{}] failed: {}", id, e.getMessage());
        }
    }

    private void fillByLabel(Page page, String labelText, String value) {
        if (value == null || value.isBlank()) return;
        try {
            Locator field = page.getByLabel(
                    labelText, new Page.GetByLabelOptions().setExact(false)
            );
            if (field.count() > 0 && field.first().isVisible()) {
                field.first().fill(value);
                log.debug("fillByLabel ['{}']", labelText);
            } else {
                log.debug("fillByLabel ['{}'] — not found or not visible", labelText);
            }
        } catch (Exception e) {
            log.warn("fillByLabel ['{}'] failed: {}", labelText, e.getMessage());
        }
    }

    private String buildSkillsString(CandidateProfile candidate) {
        if (candidate.getSkills() == null || candidate.getSkills().isEmpty()) {
            return "Linux, Python, JavaScript, open source software";
        }
        return String.join(", ", candidate.getSkills());
    }
}
