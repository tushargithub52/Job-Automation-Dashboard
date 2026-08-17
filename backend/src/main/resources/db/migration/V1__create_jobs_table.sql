-- V1: Create the jobs table
-- This is the only table needed for the scraper + automation workflow.
-- All job state is tracked here including automation status and screenshot path.

CREATE TABLE jobs (
    id                  BIGSERIAL PRIMARY KEY,
    greenhouse_job_id   BIGINT          NOT NULL,
    job_title           VARCHAR(500)    NOT NULL,
    company             VARCHAR(255)    NOT NULL,
    location            VARCHAR(500),
    job_description     TEXT,
    job_url             VARCHAR(1000)   NOT NULL,
    application_url     VARCHAR(1000)   NOT NULL,
    source              VARCHAR(255)    NOT NULL,
    status              VARCHAR(50)     NOT NULL DEFAULT 'NOT_STARTED',
    screenshot_path     VARCHAR(1000),
    failure_reason      TEXT,
    first_published_at  TIMESTAMPTZ,
    created_at          TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_greenhouse_job_id UNIQUE (greenhouse_job_id),
    CONSTRAINT chk_status CHECK (status IN (
        'NOT_STARTED',
        'PROCESSING',
        'FORM_FILLED',
        'READY_FOR_SUBMISSION',
        'SCREENSHOT_CAPTURED',
        'FAILED'
    ))
);

-- Index for dashboard search by title
CREATE INDEX idx_jobs_title ON jobs (LOWER(job_title));

-- Index for filtering by status (used by Apply to All)
CREATE INDEX idx_jobs_status ON jobs (status);

COMMENT ON TABLE jobs IS 'Scraped job openings from the Canonical Greenhouse board';
COMMENT ON COLUMN jobs.greenhouse_job_id IS 'Numeric ID from the Greenhouse API — used for deduplication';
COMMENT ON COLUMN jobs.status IS 'Current state of the automation workflow';
COMMENT ON COLUMN jobs.screenshot_path IS 'Relative path to the captured screenshot, null until automation runs';
COMMENT ON COLUMN jobs.failure_reason IS 'Human-readable failure description when status = FAILED';
