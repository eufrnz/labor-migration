-- =====================================================================
-- V1 — Normalized schema for Labor (replaces the Laravel schema).
-- * Primary keys: UUID v7 stored as UUID (time-ordered, index friendly).
-- * Documents and phones are stored as digits only; formatting is a presentation concern.
-- * Derivable data is not duplicated (see docs/ANALISE.md, section "Banco de dados").
-- Mapping from the legacy tables: docs/ANALISE.md, section 8.
-- =====================================================================

CREATE TABLE addresses (
    id          UUID           NOT NULL,
    zip_code    CHAR(8)        NOT NULL,
    street      VARCHAR(100)   NOT NULL,
    number      VARCHAR(10)    NOT NULL,
    district    VARCHAR(50)    NOT NULL,
    city        VARCHAR(50)    NOT NULL,
    state       CHAR(2)        NOT NULL,
    latitude    DECIMAL(10, 8) NULL,
    longitude   DECIMAL(11, 8) NULL,
    created_at  TIMESTAMPTZ(6)    NOT NULL,
    updated_at  TIMESTAMPTZ(6)    NOT NULL,
    PRIMARY KEY (id)
);

CREATE TABLE workers (
    id                    UUID         NOT NULL,
    name                  VARCHAR(100) NOT NULL,
    username              VARCHAR(50)  NOT NULL,
    email                 VARCHAR(100) NOT NULL,
    cpf                   CHAR(11)     NOT NULL,
    phone                 VARCHAR(11)  NOT NULL,
    birth_date            DATE         NOT NULL,
    password_hash         VARCHAR(100) NOT NULL,
    photo_path            VARCHAR(255) NULL,
    onboarding_completed  BOOLEAN      NOT NULL DEFAULT FALSE,
    address_id            UUID         NULL,
    created_at            TIMESTAMPTZ(6)  NOT NULL,
    updated_at            TIMESTAMPTZ(6)  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_workers_email UNIQUE (email),
    CONSTRAINT uk_workers_username UNIQUE (username),
    CONSTRAINT uk_workers_cpf UNIQUE (cpf),
    CONSTRAINT uk_workers_phone UNIQUE (phone),
    CONSTRAINT uk_workers_address UNIQUE (address_id),
    CONSTRAINT fk_workers_address FOREIGN KEY (address_id) REFERENCES addresses (id) ON DELETE SET NULL
);

CREATE TABLE companies (
    id                    UUID         NOT NULL,
    name                  VARCHAR(100) NOT NULL,
    email                 VARCHAR(100) NOT NULL,
    cnpj                  CHAR(14)     NOT NULL,
    phone                 VARCHAR(11)  NOT NULL,
    industry              VARCHAR(100) NOT NULL,
    description           VARCHAR(500) NULL,
    password_hash         VARCHAR(100) NOT NULL,
    logo_path             VARCHAR(255) NULL,
    onboarding_completed  BOOLEAN      NOT NULL DEFAULT FALSE,
    address_id            UUID         NULL,
    created_at            TIMESTAMPTZ(6)  NOT NULL,
    updated_at            TIMESTAMPTZ(6)  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_companies_email UNIQUE (email),
    CONSTRAINT uk_companies_cnpj UNIQUE (cnpj),
    CONSTRAINT uk_companies_phone UNIQUE (phone),
    CONSTRAINT uk_companies_address UNIQUE (address_id),
    CONSTRAINT fk_companies_address FOREIGN KEY (address_id) REFERENCES addresses (id) ON DELETE SET NULL
);

CREATE TABLE skills (
    id          UUID         NOT NULL,
    name        VARCHAR(100) NOT NULL,
    created_at  TIMESTAMPTZ(6)  NOT NULL,
    updated_at  TIMESTAMPTZ(6)  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_skills_name UNIQUE (name)
);

CREATE TABLE questions (
    id          UUID         NOT NULL,
    skill_id    UUID         NOT NULL,
    text        VARCHAR(255) NOT NULL,
    category    VARCHAR(20)  NOT NULL,
    position    SMALLINT     NOT NULL,
    created_at  TIMESTAMPTZ(6)  NOT NULL,
    updated_at  TIMESTAMPTZ(6)  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_questions_skill FOREIGN KEY (skill_id) REFERENCES skills (id) ON DELETE CASCADE,
    CONSTRAINT ck_questions_category CHECK (category IN ('DAILY', 'SOCIO_EMOTIONAL'))
);
CREATE INDEX idx_questions_skill ON questions (skill_id, position);

CREATE TABLE question_options (
    id           UUID         NOT NULL,
    question_id  UUID         NOT NULL,
    text         VARCHAR(255) NOT NULL,
    points       SMALLINT     NOT NULL,
    position     SMALLINT     NOT NULL,
    created_at   TIMESTAMPTZ(6)  NOT NULL,
    updated_at   TIMESTAMPTZ(6)  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_question_options_question FOREIGN KEY (question_id) REFERENCES questions (id) ON DELETE CASCADE
);
CREATE INDEX idx_question_options_question ON question_options (question_id, position);

CREATE TABLE worker_skills (
    worker_id   UUID  NOT NULL,
    skill_id    UUID  NOT NULL,
    PRIMARY KEY (worker_id, skill_id),
    CONSTRAINT fk_worker_skills_worker FOREIGN KEY (worker_id) REFERENCES workers (id) ON DELETE CASCADE,
    CONSTRAINT fk_worker_skills_skill FOREIGN KEY (skill_id) REFERENCES skills (id) ON DELETE CASCADE
);
CREATE INDEX idx_worker_skills_skill ON worker_skills (skill_id);

-- Skill and points are derived from question/option (the legacy table duplicated both).
CREATE TABLE worker_answers (
    id           UUID  NOT NULL,
    worker_id    UUID  NOT NULL,
    question_id  UUID  NOT NULL,
    option_id    UUID  NOT NULL,
    created_at   TIMESTAMPTZ(6) NOT NULL,
    updated_at   TIMESTAMPTZ(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_worker_answers_question UNIQUE (worker_id, question_id),
    CONSTRAINT fk_worker_answers_worker FOREIGN KEY (worker_id) REFERENCES workers (id) ON DELETE CASCADE,
    CONSTRAINT fk_worker_answers_question FOREIGN KEY (question_id) REFERENCES questions (id) ON DELETE CASCADE,
    CONSTRAINT fk_worker_answers_option FOREIGN KEY (option_id) REFERENCES question_options (id) ON DELETE CASCADE
);
CREATE INDEX idx_worker_answers_option ON worker_answers (option_id);

CREATE TABLE jobs (
    id           UUID           NOT NULL,
    company_id   UUID           NOT NULL,
    skill_id     UUID           NOT NULL,
    title        VARCHAR(100)   NOT NULL,
    description  TEXT           NOT NULL,
    pay_amount   DECIMAL(10, 2) NOT NULL,
    work_date    DATE           NOT NULL,
    start_time   TIME           NOT NULL,
    end_time     TIME           NOT NULL,
    image_path   VARCHAR(255)   NULL,
    status       VARCHAR(10)    NOT NULL DEFAULT 'OPEN',
    created_at   TIMESTAMPTZ(6)    NOT NULL,
    updated_at   TIMESTAMPTZ(6)    NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_jobs_company FOREIGN KEY (company_id) REFERENCES companies (id) ON DELETE CASCADE,
    CONSTRAINT fk_jobs_skill FOREIGN KEY (skill_id) REFERENCES skills (id),
    CONSTRAINT ck_jobs_status CHECK (status IN ('OPEN', 'CLOSED')),
    CONSTRAINT ck_jobs_pay CHECK (pay_amount >= 0)
);
CREATE INDEX idx_jobs_company ON jobs (company_id, created_at);
CREATE INDEX idx_jobs_feed ON jobs (skill_id, status, work_date);

-- A worker "liking" a job is applying to it (legacy: candidaturas_tb + vaga_curtidas).
-- The company decision lives in status (legacy: candidatos_curtidos + candidaturas.status).
CREATE TABLE job_applications (
    id           UUID  NOT NULL,
    job_id       UUID  NOT NULL,
    worker_id    UUID  NOT NULL,
    status       VARCHAR(10) NOT NULL DEFAULT 'PENDING',
    match_score  INTEGER     NOT NULL DEFAULT 0,
    decided_at   TIMESTAMPTZ(6) NULL,
    created_at   TIMESTAMPTZ(6) NOT NULL,
    updated_at   TIMESTAMPTZ(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_job_applications_job_worker UNIQUE (job_id, worker_id),
    CONSTRAINT fk_job_applications_job FOREIGN KEY (job_id) REFERENCES jobs (id) ON DELETE CASCADE,
    CONSTRAINT fk_job_applications_worker FOREIGN KEY (worker_id) REFERENCES workers (id) ON DELETE CASCADE,
    CONSTRAINT ck_job_applications_status CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED')),
    CONSTRAINT ck_job_applications_score CHECK (match_score BETWEEN 0 AND 100)
);
CREATE INDEX idx_job_applications_worker ON job_applications (worker_id, created_at);
CREATE INDEX idx_job_applications_job_status ON job_applications (job_id, status, match_score);

-- Jobs the worker swiped away (legacy: file cache with 7-day expiry).
CREATE TABLE job_dismissals (
    worker_id   UUID  NOT NULL,
    job_id      UUID  NOT NULL,
    created_at  TIMESTAMPTZ(6) NOT NULL,
    PRIMARY KEY (worker_id, job_id),
    CONSTRAINT fk_job_dismissals_worker FOREIGN KEY (worker_id) REFERENCES workers (id) ON DELETE CASCADE,
    CONSTRAINT fk_job_dismissals_job FOREIGN KEY (job_id) REFERENCES jobs (id) ON DELETE CASCADE
);
CREATE INDEX idx_job_dismissals_job ON job_dismissals (job_id);

CREATE TABLE job_views (
    worker_id   UUID  NOT NULL,
    job_id      UUID  NOT NULL,
    created_at  TIMESTAMPTZ(6) NOT NULL,
    PRIMARY KEY (worker_id, job_id),
    CONSTRAINT fk_job_views_worker FOREIGN KEY (worker_id) REFERENCES workers (id) ON DELETE CASCADE,
    CONSTRAINT fk_job_views_job FOREIGN KEY (job_id) REFERENCES jobs (id) ON DELETE CASCADE
);
CREATE INDEX idx_job_views_job ON job_views (job_id);

-- Date, time and pay come from the job (the legacy table copied them).
CREATE TABLE shifts (
    id            UUID  NOT NULL,
    job_id        UUID  NOT NULL,
    worker_id     UUID  NOT NULL,
    status        VARCHAR(10) NOT NULL DEFAULT 'PENDING',
    created_at    TIMESTAMPTZ(6) NOT NULL,
    updated_at    TIMESTAMPTZ(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_shifts_job_worker UNIQUE (job_id, worker_id),
    CONSTRAINT fk_shifts_job FOREIGN KEY (job_id) REFERENCES jobs (id) ON DELETE CASCADE,
    CONSTRAINT fk_shifts_worker FOREIGN KEY (worker_id) REFERENCES workers (id) ON DELETE CASCADE,
    CONSTRAINT ck_shifts_status CHECK (status IN ('PENDING', 'CONFIRMED'))
);
CREATE INDEX idx_shifts_worker ON shifts (worker_id, created_at);

-- Financial snapshot taken when a shift is confirmed (amount is frozen on purpose).
CREATE TABLE company_expenses (
    id            UUID           NOT NULL,
    shift_id      UUID           NOT NULL,
    amount        DECIMAL(10, 2) NOT NULL,
    confirmed_at  TIMESTAMPTZ(6)    NOT NULL,
    created_at    TIMESTAMPTZ(6)    NOT NULL,
    updated_at    TIMESTAMPTZ(6)    NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_company_expenses_shift UNIQUE (shift_id),
    CONSTRAINT fk_company_expenses_shift FOREIGN KEY (shift_id) REFERENCES shifts (id) ON DELETE CASCADE
);

-- One review per (shift, author side). The reviewee is derived from the shift.
CREATE TABLE reviews (
    id           UUID         NOT NULL,
    shift_id     UUID         NOT NULL,
    author_type  VARCHAR(10)  NOT NULL,
    rating       INTEGER      NOT NULL,
    comment      VARCHAR(1000) NULL,
    created_at   TIMESTAMPTZ(6)  NOT NULL,
    updated_at   TIMESTAMPTZ(6)  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_reviews_shift_author UNIQUE (shift_id, author_type),
    CONSTRAINT fk_reviews_shift FOREIGN KEY (shift_id) REFERENCES shifts (id) ON DELETE CASCADE,
    CONSTRAINT ck_reviews_author CHECK (author_type IN ('WORKER', 'COMPANY')),
    CONSTRAINT ck_reviews_rating CHECK (rating BETWEEN 1 AND 5)
);

-- A conversation is the (worker, company) pair; sender tells who wrote the message.
CREATE TABLE messages (
    id               UUID          NOT NULL,
    worker_id        UUID          NOT NULL,
    company_id       UUID          NOT NULL,
    sender           VARCHAR(10)   NOT NULL,
    body             VARCHAR(1000) NULL,
    attachment_path  VARCHAR(255)  NULL,
    read_at          TIMESTAMPTZ(6)   NULL,
    sent_at          TIMESTAMPTZ(6)   NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_messages_worker FOREIGN KEY (worker_id) REFERENCES workers (id) ON DELETE CASCADE,
    CONSTRAINT fk_messages_company FOREIGN KEY (company_id) REFERENCES companies (id) ON DELETE CASCADE,
    CONSTRAINT ck_messages_sender CHECK (sender IN ('WORKER', 'COMPANY')),
    CONSTRAINT ck_messages_content CHECK (body IS NOT NULL OR attachment_path IS NOT NULL)
);
CREATE INDEX idx_messages_conversation ON messages (worker_id, company_id, sent_at);
CREATE INDEX idx_messages_company ON messages (company_id, sent_at);

-- Only the SHA-256 hash of opaque tokens is stored.
CREATE TABLE refresh_tokens (
    id            UUID  NOT NULL,
    token_hash    CHAR(64)    NOT NULL,
    account_type  VARCHAR(10) NOT NULL,
    account_id    UUID  NOT NULL,
    remember_me   BOOLEAN     NOT NULL,
    expires_at    TIMESTAMPTZ(6) NOT NULL,
    revoked_at    TIMESTAMPTZ(6) NULL,
    created_at    TIMESTAMPTZ(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_refresh_tokens_hash UNIQUE (token_hash)
);
CREATE INDEX idx_refresh_tokens_account ON refresh_tokens (account_type, account_id);

CREATE TABLE password_reset_tokens (
    id            UUID  NOT NULL,
    token_hash    CHAR(64)    NOT NULL,
    account_type  VARCHAR(10) NOT NULL,
    account_id    UUID  NOT NULL,
    expires_at    TIMESTAMPTZ(6) NOT NULL,
    used_at       TIMESTAMPTZ(6) NULL,
    created_at    TIMESTAMPTZ(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_password_reset_tokens_hash UNIQUE (token_hash)
);
CREATE INDEX idx_password_reset_tokens_account ON password_reset_tokens (account_type, account_id);
