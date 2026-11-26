-- =====================================================================
-- V1 — Normalized schema for Labor (replaces the Laravel schema).
-- * Primary keys: UUID v7 stored as BINARY(16) (time-ordered, index friendly).
-- * Documents and phones are stored as digits only; formatting is a presentation concern.
-- * Derivable data is not duplicated (see docs/ANALISE.md, section "Banco de dados").
-- Mapping from the legacy tables: docs/ANALISE.md, section 8.
-- =====================================================================

CREATE TABLE addresses (
    id          BINARY(16)     NOT NULL,
    zip_code    CHAR(8)        NOT NULL,
    street      VARCHAR(100)   NOT NULL,
    number      VARCHAR(10)    NOT NULL,
    district    VARCHAR(50)    NOT NULL,
    city        VARCHAR(50)    NOT NULL,
    state       CHAR(2)        NOT NULL,
    latitude    DECIMAL(10, 8) NULL,
    longitude   DECIMAL(11, 8) NULL,
    created_at  DATETIME(6)    NOT NULL,
    updated_at  DATETIME(6)    NOT NULL,
    PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE workers (
    id                    BINARY(16)   NOT NULL,
    name                  VARCHAR(100) NOT NULL,
    username              VARCHAR(50)  NOT NULL,
    email                 VARCHAR(100) NOT NULL,
    cpf                   CHAR(11)     NOT NULL,
    phone                 VARCHAR(11)  NOT NULL,
    birth_date            DATE         NOT NULL,
    password_hash         VARCHAR(100) NOT NULL,
    photo_path            VARCHAR(255) NULL,
    onboarding_completed  BOOLEAN      NOT NULL DEFAULT FALSE,
    address_id            BINARY(16)   NULL,
    created_at            DATETIME(6)  NOT NULL,
    updated_at            DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_workers_email (email),
    UNIQUE KEY uk_workers_username (username),
    UNIQUE KEY uk_workers_cpf (cpf),
    UNIQUE KEY uk_workers_phone (phone),
    UNIQUE KEY uk_workers_address (address_id),
    CONSTRAINT fk_workers_address FOREIGN KEY (address_id) REFERENCES addresses (id) ON DELETE SET NULL
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE companies (
    id                    BINARY(16)   NOT NULL,
    name                  VARCHAR(100) NOT NULL,
    email                 VARCHAR(100) NOT NULL,
    cnpj                  CHAR(14)     NOT NULL,
    phone                 VARCHAR(11)  NOT NULL,
    industry              VARCHAR(100) NOT NULL,
    description           VARCHAR(500) NULL,
    password_hash         VARCHAR(100) NOT NULL,
    logo_path             VARCHAR(255) NULL,
    onboarding_completed  BOOLEAN      NOT NULL DEFAULT FALSE,
    address_id            BINARY(16)   NULL,
    created_at            DATETIME(6)  NOT NULL,
    updated_at            DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_companies_email (email),
    UNIQUE KEY uk_companies_cnpj (cnpj),
    UNIQUE KEY uk_companies_phone (phone),
    UNIQUE KEY uk_companies_address (address_id),
    CONSTRAINT fk_companies_address FOREIGN KEY (address_id) REFERENCES addresses (id) ON DELETE SET NULL
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE skills (
    id          BINARY(16)   NOT NULL,
    name        VARCHAR(100) NOT NULL,
    created_at  DATETIME(6)  NOT NULL,
    updated_at  DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_skills_name (name)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE questions (
    id          BINARY(16)   NOT NULL,
    skill_id    BINARY(16)   NOT NULL,
    text        VARCHAR(255) NOT NULL,
    category    VARCHAR(20)  NOT NULL,
    position    SMALLINT     NOT NULL,
    created_at  DATETIME(6)  NOT NULL,
    updated_at  DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    KEY idx_questions_skill (skill_id, position),
    CONSTRAINT fk_questions_skill FOREIGN KEY (skill_id) REFERENCES skills (id) ON DELETE CASCADE,
    CONSTRAINT ck_questions_category CHECK (category IN ('DAILY', 'SOCIO_EMOTIONAL'))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE question_options (
    id           BINARY(16)   NOT NULL,
    question_id  BINARY(16)   NOT NULL,
    text         VARCHAR(255) NOT NULL,
    points       SMALLINT     NOT NULL,
    position     SMALLINT     NOT NULL,
    created_at   DATETIME(6)  NOT NULL,
    updated_at   DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    KEY idx_question_options_question (question_id, position),
    CONSTRAINT fk_question_options_question FOREIGN KEY (question_id) REFERENCES questions (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE worker_skills (
    worker_id   BINARY(16)  NOT NULL,
    skill_id    BINARY(16)  NOT NULL,
    PRIMARY KEY (worker_id, skill_id),
    KEY idx_worker_skills_skill (skill_id),
    CONSTRAINT fk_worker_skills_worker FOREIGN KEY (worker_id) REFERENCES workers (id) ON DELETE CASCADE,
    CONSTRAINT fk_worker_skills_skill FOREIGN KEY (skill_id) REFERENCES skills (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- Skill and points are derived from question/option (the legacy table duplicated both).
CREATE TABLE worker_answers (
    id           BINARY(16)  NOT NULL,
    worker_id    BINARY(16)  NOT NULL,
    question_id  BINARY(16)  NOT NULL,
    option_id    BINARY(16)  NOT NULL,
    created_at   DATETIME(6) NOT NULL,
    updated_at   DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_worker_answers_question (worker_id, question_id),
    KEY idx_worker_answers_option (option_id),
    CONSTRAINT fk_worker_answers_worker FOREIGN KEY (worker_id) REFERENCES workers (id) ON DELETE CASCADE,
    CONSTRAINT fk_worker_answers_question FOREIGN KEY (question_id) REFERENCES questions (id) ON DELETE CASCADE,
    CONSTRAINT fk_worker_answers_option FOREIGN KEY (option_id) REFERENCES question_options (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE jobs (
    id           BINARY(16)     NOT NULL,
    company_id   BINARY(16)     NOT NULL,
    skill_id     BINARY(16)     NOT NULL,
    title        VARCHAR(100)   NOT NULL,
    description  TEXT           NOT NULL,
    pay_amount   DECIMAL(10, 2) NOT NULL,
    work_date    DATE           NOT NULL,
    start_time   TIME           NOT NULL,
    end_time     TIME           NOT NULL,
    image_path   VARCHAR(255)   NULL,
    status       VARCHAR(10)    NOT NULL DEFAULT 'OPEN',
    created_at   DATETIME(6)    NOT NULL,
    updated_at   DATETIME(6)    NOT NULL,
    PRIMARY KEY (id),
    KEY idx_jobs_company (company_id, created_at),
    KEY idx_jobs_feed (skill_id, status, work_date),
    CONSTRAINT fk_jobs_company FOREIGN KEY (company_id) REFERENCES companies (id) ON DELETE CASCADE,
    CONSTRAINT fk_jobs_skill FOREIGN KEY (skill_id) REFERENCES skills (id),
    CONSTRAINT ck_jobs_status CHECK (status IN ('OPEN', 'CLOSED')),
    CONSTRAINT ck_jobs_pay CHECK (pay_amount >= 0)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- A worker "liking" a job is applying to it (legacy: candidaturas_tb + vaga_curtidas).
-- The company decision lives in status (legacy: candidatos_curtidos + candidaturas.status).
CREATE TABLE job_applications (
    id           BINARY(16)  NOT NULL,
    job_id       BINARY(16)  NOT NULL,
    worker_id    BINARY(16)  NOT NULL,
    status       VARCHAR(10) NOT NULL DEFAULT 'PENDING',
    match_score  TINYINT     NOT NULL DEFAULT 0,
    decided_at   DATETIME(6) NULL,
    created_at   DATETIME(6) NOT NULL,
    updated_at   DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_job_applications_job_worker (job_id, worker_id),
    KEY idx_job_applications_worker (worker_id, created_at),
    KEY idx_job_applications_job_status (job_id, status, match_score),
    CONSTRAINT fk_job_applications_job FOREIGN KEY (job_id) REFERENCES jobs (id) ON DELETE CASCADE,
    CONSTRAINT fk_job_applications_worker FOREIGN KEY (worker_id) REFERENCES workers (id) ON DELETE CASCADE,
    CONSTRAINT ck_job_applications_status CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED')),
    CONSTRAINT ck_job_applications_score CHECK (match_score BETWEEN 0 AND 100)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- Jobs the worker swiped away (legacy: file cache with 7-day expiry).
CREATE TABLE job_dismissals (
    worker_id   BINARY(16)  NOT NULL,
    job_id      BINARY(16)  NOT NULL,
    created_at  DATETIME(6) NOT NULL,
    PRIMARY KEY (worker_id, job_id),
    KEY idx_job_dismissals_job (job_id),
    CONSTRAINT fk_job_dismissals_worker FOREIGN KEY (worker_id) REFERENCES workers (id) ON DELETE CASCADE,
    CONSTRAINT fk_job_dismissals_job FOREIGN KEY (job_id) REFERENCES jobs (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE job_views (
    worker_id   BINARY(16)  NOT NULL,
    job_id      BINARY(16)  NOT NULL,
    created_at  DATETIME(6) NOT NULL,
    PRIMARY KEY (worker_id, job_id),
    KEY idx_job_views_job (job_id),
    CONSTRAINT fk_job_views_worker FOREIGN KEY (worker_id) REFERENCES workers (id) ON DELETE CASCADE,
    CONSTRAINT fk_job_views_job FOREIGN KEY (job_id) REFERENCES jobs (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- Date, time and pay come from the job (the legacy table copied them).
CREATE TABLE shifts (
    id            BINARY(16)  NOT NULL,
    job_id        BINARY(16)  NOT NULL,
    worker_id     BINARY(16)  NOT NULL,
    status        VARCHAR(10) NOT NULL DEFAULT 'PENDING',
    created_at    DATETIME(6) NOT NULL,
    updated_at    DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_shifts_job_worker (job_id, worker_id),
    KEY idx_shifts_worker (worker_id, created_at),
    CONSTRAINT fk_shifts_job FOREIGN KEY (job_id) REFERENCES jobs (id) ON DELETE CASCADE,
    CONSTRAINT fk_shifts_worker FOREIGN KEY (worker_id) REFERENCES workers (id) ON DELETE CASCADE,
    CONSTRAINT ck_shifts_status CHECK (status IN ('PENDING', 'CONFIRMED'))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- Financial snapshot taken when a shift is confirmed (amount is frozen on purpose).
CREATE TABLE company_expenses (
    id            BINARY(16)     NOT NULL,
    shift_id      BINARY(16)     NOT NULL,
    amount        DECIMAL(10, 2) NOT NULL,
    confirmed_at  DATETIME(6)    NOT NULL,
    created_at    DATETIME(6)    NOT NULL,
    updated_at    DATETIME(6)    NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_company_expenses_shift (shift_id),
    CONSTRAINT fk_company_expenses_shift FOREIGN KEY (shift_id) REFERENCES shifts (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- One review per (shift, author side). The reviewee is derived from the shift.
CREATE TABLE reviews (
    id           BINARY(16)   NOT NULL,
    shift_id     BINARY(16)   NOT NULL,
    author_type  VARCHAR(10)  NOT NULL,
    rating       TINYINT      NOT NULL,
    comment      VARCHAR(1000) NULL,
    created_at   DATETIME(6)  NOT NULL,
    updated_at   DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_reviews_shift_author (shift_id, author_type),
    CONSTRAINT fk_reviews_shift FOREIGN KEY (shift_id) REFERENCES shifts (id) ON DELETE CASCADE,
    CONSTRAINT ck_reviews_author CHECK (author_type IN ('WORKER', 'COMPANY')),
    CONSTRAINT ck_reviews_rating CHECK (rating BETWEEN 1 AND 5)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- A conversation is the (worker, company) pair; sender tells who wrote the message.
CREATE TABLE messages (
    id               BINARY(16)    NOT NULL,
    worker_id        BINARY(16)    NOT NULL,
    company_id       BINARY(16)    NOT NULL,
    sender           VARCHAR(10)   NOT NULL,
    body             VARCHAR(1000) NULL,
    attachment_path  VARCHAR(255)  NULL,
    read_at          DATETIME(6)   NULL,
    sent_at          DATETIME(6)   NOT NULL,
    PRIMARY KEY (id),
    KEY idx_messages_conversation (worker_id, company_id, sent_at),
    KEY idx_messages_company (company_id, sent_at),
    CONSTRAINT fk_messages_worker FOREIGN KEY (worker_id) REFERENCES workers (id) ON DELETE CASCADE,
    CONSTRAINT fk_messages_company FOREIGN KEY (company_id) REFERENCES companies (id) ON DELETE CASCADE,
    CONSTRAINT ck_messages_sender CHECK (sender IN ('WORKER', 'COMPANY')),
    CONSTRAINT ck_messages_content CHECK (body IS NOT NULL OR attachment_path IS NOT NULL)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- Only the SHA-256 hash of opaque tokens is stored.
CREATE TABLE refresh_tokens (
    id            BINARY(16)  NOT NULL,
    token_hash    CHAR(64)    NOT NULL,
    account_type  VARCHAR(10) NOT NULL,
    account_id    BINARY(16)  NOT NULL,
    remember_me   BOOLEAN     NOT NULL,
    expires_at    DATETIME(6) NOT NULL,
    revoked_at    DATETIME(6) NULL,
    created_at    DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_refresh_tokens_hash (token_hash),
    KEY idx_refresh_tokens_account (account_type, account_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE password_reset_tokens (
    id            BINARY(16)  NOT NULL,
    token_hash    CHAR(64)    NOT NULL,
    account_type  VARCHAR(10) NOT NULL,
    account_id    BINARY(16)  NOT NULL,
    expires_at    DATETIME(6) NOT NULL,
    used_at       DATETIME(6) NULL,
    created_at    DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_password_reset_tokens_hash (token_hash),
    KEY idx_password_reset_tokens_account (account_type, account_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;
