# Job Automation Dashboard

An automated job application dashboard that scrapes job listings from a Greenhouse-based career page, displays them in a web dashboard, and automates the application workflow using a headless browser.

---

## Demo

> 📹 **[Watch Demo Video](https://drive.google.com/file/d/1Nm4HHpWaVpEQvbmr3pIWU1aMVU4SiVfM/view?usp=sharing)** — full end-to-end walkthrough of scraping, automation, and screenshot capture

### Dashboard — Job Listings
![Dashboard Jobs](docs/dashboard-jobs.png)

### Job Detail View
![Job Card Detail](docs/dashboard-card-detail.png)

### Automation in Action
![Automation Form Fill](docs/automation-form.png)

### Screenshot Proof (captured at final review stage)
![Screenshot Proof](docs/screenshot-proof.png)

---

## Project Overview

This system collects job openings from Canonical's public Greenhouse career page, stores them in a PostgreSQL database, and provides automated application workflows. For each selected job, a headless browser navigates to the Greenhouse application page, fills in all available fields using a stored candidate profile, uploads a resume, and captures a screenshot at the final review stage — stopping before the actual submission.

**The system never submits a real job application.**

---

## Technology Stack

| Layer | Technology |
|-------|-----------|
| Frontend | React 18, Vite, Tailwind CSS |
| Backend | Spring Boot 3.3, Java 21 |
| Database | PostgreSQL |
| Browser Automation | Playwright for Java (Chromium) |
| Job Collection | Spring Boot + Greenhouse Jobs API (REST) |
| Candidate Data | JSON file (`data/candidate.json`) |
| Resume | PDF file (`data/resume.pdf`) |
| Screenshot Storage | Local filesystem (`screenshots/`) |
| Build Tool | Maven |

---

## Prerequisites

- Java 21 or higher
- Maven 3.8+
- Node.js 18+ and npm
- PostgreSQL 14+
- Internet access (to reach the Greenhouse API)

---

## Installation Steps

### 1. Clone the repository

```bash
git clone https://github.com/tushargithub52/Job-Automation-Dashboard.git
cd job-automation-dashboard
```

### 2. Set up environment variables

```bash
cp .env.example .env
```

Open `.env` and fill in your values:

```env
DB_HOST=localhost
DB_PORT=5432
DB_NAME=job_automation_db
DB_USERNAME=postgres
DB_PASSWORD=your_password_here
```

All other values have sensible defaults and do not need to change for local development.

### 3. Create the PostgreSQL database

```sql
psql -U postgres -c "CREATE DATABASE job_automation_db;"
```

### 4. Install Playwright browser binaries

Playwright downloads Chromium automatically on first run. To pre-install:

```bash
cd backend
mvn package -DskipTests -q
java -cp "target/job-automation-backend-1.0.0.jar" com.microsoft.playwright.CLI install chromium
```

### 5. Install frontend dependencies

```bash
cd frontend
npm install
```

---

## How to Start the Application

### Export environment variables (Windows PowerShell)

```powershell
Get-Content .env | ForEach-Object {
    if ($_ -match '^\s*([^#][^=]*)=(.*)$') {
        [System.Environment]::SetEnvironmentVariable($matches[1].Trim(), $matches[2].Trim(), 'Process')
    }
}
```

### Start the backend

```bash
cd backend
mvn package -DskipTests -q
java -jar target/job-automation-backend-1.0.0.jar
```

The backend starts on `http://localhost:8080`.  
Flyway runs the database migration automatically on startup.

### Start the frontend

In a separate terminal:

```bash
cd frontend
npm run dev
```

The dashboard is available at `http://localhost:5173`.

---

## How to Run the Scraper

**Via the dashboard:**  
Click the **"Scrape Jobs"** button in the top-right of the dashboard.

**Via API:**

```bash
curl -X POST http://localhost:8080/api/jobs/scrape
```

This fetches jobs from the Canonical Greenhouse board, selects the 15 most recently published, and stores new ones in the database. Duplicate jobs (already in DB) are skipped automatically.

---

## How to Configure Candidate Data

The candidate profile is stored at `data/candidate.json`. Edit this file to change the details used during form filling:

```json
{
  "firstName": "Rahul",
  "lastName": "Sharma",
  "email": "rahul.sharma@example.com",
  "phone": "+91 9000000000",
  "location": "Bangalore",
  "linkedin": "https://linkedin.com/in/example",
  "github": "https://github.com/example",
  "education": "B.E. Computer Science",
  "experience": "Fresher",
  "skills": ["JavaScript", "React", "Node.js", "Python"],
  "resume": "./data/resume.pdf"
}
```

Replace `data/resume.pdf` with your own PDF resume file.

---

## How to Run Individual Application Automation

**Via the dashboard:**  
Click the **"Apply"** button on any job card, or open the card detail modal and click **"Apply Now"**.

**Via API:**

```bash
curl -X POST http://localhost:8080/api/applications/{jobId}/apply
```

Replace `{jobId}` with the database ID of the job (visible in `GET /api/jobs`).

The automation will:
1. Launch a headless Chromium browser
2. Navigate to the Greenhouse application page
3. Fill all available form fields using the candidate profile
4. Upload the resume
5. Attempt to fill custom questions with safe dummy answers
6. Detect the final review/submit stage
7. Capture a full-page screenshot
8. **Stop — without clicking Submit**

---

## How to Run Apply to All

**Via the dashboard:**  
Click the **"Apply to All"** button in the header. It shows the count of pending jobs in parentheses.

**Via API:**

```bash
curl -X POST http://localhost:8080/api/applications/apply-all
```

This processes all jobs with status `NOT_STARTED` or `FAILED` sequentially. A failure on one job does not stop the rest of the queue. Each job's failure reason is recorded in the database.

---

## Where Screenshots Are Stored

Screenshots are saved to the `screenshots/` directory at the project root:

```
screenshots/
├── job_1.png
├── job_2.png
├── job_3.png
...
```

Each screenshot captures the full application form at the final review stage (before the Submit button).

Screenshots are accessible via the dashboard (click the thumbnail on any completed job card, or open the detail modal) or directly via the API:

```bash
curl http://localhost:8080/api/applications/{jobId}/screenshot --output screenshot.png
```

---

## API Reference

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/jobs` | List all collected jobs (supports `?search=` query) |
| GET | `/api/jobs/{id}` | Get a single job by ID |
| POST | `/api/jobs/scrape` | Trigger job collection from Greenhouse |
| POST | `/api/applications/{jobId}/apply` | Run automation for one job |
| POST | `/api/applications/apply-all` | Run automation for all pending jobs |
| GET | `/api/applications/{jobId}/status` | Get current automation status |
| GET | `/api/applications/{jobId}/screenshot` | Serve the captured screenshot |
| GET | `/api/candidate` | Get the loaded candidate profile |

---

## Application Status Lifecycle

```
NOT_STARTED → PROCESSING → FORM_FILLED → READY_FOR_SUBMISSION → SCREENSHOT_CAPTURED
                                                                        ↓
                                                                     FAILED
```

| Status | Meaning |
|--------|---------|
| NOT_STARTED | Job scraped, automation not yet run |
| PROCESSING | Browser launched, automation in progress |
| FORM_FILLED | All available fields have been filled |
| READY_FOR_SUBMISSION | Submit button detected — at final stage |
| SCREENSHOT_CAPTURED | Screenshot taken, automation complete |
| FAILED | Error occurred — see `failureReason` field |

---

## Known Limitations

- **React-Select dropdowns:** Greenhouse uses a custom React-Select component for all dropdown fields. Most dropdowns are handled correctly. Some Canonical-specific fields with unusual option values may not select the expected option and fall back to the first available choice.

- **Custom questions vary by job:** Each job can have different custom questions. The automation handles all known Canonical question patterns. Unknown required questions result in a `FAILED` status with reason `"Manual intervention required — N required field(s) could not be filled automatically"`. A screenshot is still captured as evidence.

- **Resume upload:** The automation sets the file directly on the hidden file input. This works reliably for standard Greenhouse forms but may not work if a specific job uses a third-party upload widget.

- **Multi-page forms:** The automation handles single-page Greenhouse forms. Jobs with multi-step application wizards may not fully complete.

- **Headless mode:** Running with `AUTOMATION_HEADLESS=true` (default) is faster but may occasionally behave differently from a real browser. Set `AUTOMATION_HEADLESS=false` for debugging.

- **Rate limiting:** Running Apply to All on all 15 jobs consecutively may trigger Greenhouse's rate limiting. If this occurs, increase `AUTOMATION_SLOW_MO` in `.env`.

---

## ⚠️ Important — Applications Are Never Submitted

This system is built strictly for demonstration and assessment purposes.

- The automation **never clicks the Submit button**
- No real job applications are sent to any employer
- All candidate information used is dummy/test data
- CAPTCHA challenges are detected and respected — never bypassed

