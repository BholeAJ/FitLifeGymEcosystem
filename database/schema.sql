-- ============================================================================
--  FitLife Gym Ecosystem - Database Schema
--  Target: MySQL 8.x  (also compatible with MariaDB 10.5+)
--  Author: INFO 5100 - Application Engineering & Development - Final Project
-- ----------------------------------------------------------------------------
--  Run with:   mysql -h 127.0.0.1 -P 3306 -u root -p < schema.sql
--  or let the application create it automatically on first launch
--  (see com.fitlife.db.DatabaseInitializer).
-- ============================================================================

CREATE DATABASE IF NOT EXISTS fitlife_db
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE fitlife_db;

-- Drop in reverse dependency order so the script is re-runnable.
DROP TABLE IF EXISTS audit_log;
DROP TABLE IF EXISTS work_request;
DROP TABLE IF EXISTS medical_record;
DROP TABLE IF EXISTS training_session;
DROP TABLE IF EXISTS equipment;
DROP TABLE IF EXISTS membership;
DROP TABLE IF EXISTS membership_plan;
DROP TABLE IF EXISTS user_account;
DROP TABLE IF EXISTS person;
DROP TABLE IF EXISTS organization;
DROP TABLE IF EXISTS enterprise;

-- ----------------------------------------------------------------------------
-- 1. ENTERPRISE  (top of the ecosystem hierarchy)
-- ----------------------------------------------------------------------------
CREATE TABLE enterprise (
    enterprise_id    INT AUTO_INCREMENT PRIMARY KEY,
    name             VARCHAR(120)  NOT NULL UNIQUE,
    enterprise_type  ENUM('FITNESS','HEALTHCARE','SYSTEM') NOT NULL,
    address          VARCHAR(200),
    contact_email    VARCHAR(120),
    contact_phone    VARCHAR(30),
    created_date     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 2. ORGANIZATION  (a department/unit that belongs to one enterprise)
-- ----------------------------------------------------------------------------
CREATE TABLE organization (
    organization_id  INT AUTO_INCREMENT PRIMARY KEY,
    enterprise_id    INT NOT NULL,
    name             VARCHAR(120) NOT NULL,
    org_type         ENUM('SYSTEM_ADMIN','MEMBERSHIP','TRAINING','MAINTENANCE',
                          'MEDICAL_CLEARANCE','PHYSIOTHERAPY') NOT NULL,
    description      VARCHAR(255),
    created_date     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_org_enterprise FOREIGN KEY (enterprise_id)
        REFERENCES enterprise(enterprise_id) ON DELETE CASCADE,
    CONSTRAINT uq_org_name UNIQUE (enterprise_id, name)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 3. PERSON  (demographic identity - separated from the login account)
-- ----------------------------------------------------------------------------
CREATE TABLE person (
    person_id      INT AUTO_INCREMENT PRIMARY KEY,
    first_name     VARCHAR(60)  NOT NULL,
    last_name      VARCHAR(60)  NOT NULL,
    email          VARCHAR(120) NOT NULL UNIQUE,
    phone          VARCHAR(30),
    date_of_birth  DATE,
    gender         ENUM('MALE','FEMALE','OTHER','UNDISCLOSED') DEFAULT 'UNDISCLOSED',
    address        VARCHAR(200),
    created_date   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 4. USER_ACCOUNT  (login + the role a person plays inside one organization)
-- ----------------------------------------------------------------------------
CREATE TABLE user_account (
    user_id         INT AUTO_INCREMENT PRIMARY KEY,
    person_id       INT NOT NULL UNIQUE,
    organization_id INT NOT NULL,
    username        VARCHAR(60)  NOT NULL UNIQUE,
    password_hash   VARCHAR(128) NOT NULL,
    salt            VARCHAR(64)  NOT NULL,
    role            ENUM('SYSTEM_ADMIN','GYM_ADMIN','CLINIC_ADMIN','MEMBER',
                         'TRAINER','DOCTOR','PHYSIOTHERAPIST','MAINTENANCE_STAFF')
                    NOT NULL,
    status          ENUM('ACTIVE','INACTIVE','SUSPENDED') NOT NULL DEFAULT 'ACTIVE',
    created_date    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_login      DATETIME NULL,
    CONSTRAINT fk_user_person FOREIGN KEY (person_id)
        REFERENCES person(person_id) ON DELETE CASCADE,
    CONSTRAINT fk_user_org FOREIGN KEY (organization_id)
        REFERENCES organization(organization_id) ON DELETE RESTRICT
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 5. MEMBERSHIP_PLAN  (catalogue offered by the gym enterprise)
-- ----------------------------------------------------------------------------
CREATE TABLE membership_plan (
    plan_id          INT AUTO_INCREMENT PRIMARY KEY,
    plan_name        VARCHAR(80) NOT NULL UNIQUE,
    price            DECIMAL(10,2) NOT NULL,
    duration_months  INT NOT NULL,
    description      VARCHAR(255),
    active           BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 6. MEMBERSHIP  (a member's subscription to a plan)
-- ----------------------------------------------------------------------------
CREATE TABLE membership (
    membership_id   INT AUTO_INCREMENT PRIMARY KEY,
    member_user_id  INT NOT NULL,
    plan_id         INT NOT NULL,
    start_date      DATE NOT NULL,
    end_date        DATE NOT NULL,
    status          ENUM('PENDING','ACTIVE','EXPIRED','CANCELLED')
                    NOT NULL DEFAULT 'PENDING',
    amount_paid     DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    created_date    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_membership_user FOREIGN KEY (member_user_id)
        REFERENCES user_account(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_membership_plan FOREIGN KEY (plan_id)
        REFERENCES membership_plan(plan_id) ON DELETE RESTRICT
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 7. EQUIPMENT  (assets owned by a gym organization)
-- ----------------------------------------------------------------------------
CREATE TABLE equipment (
    equipment_id      INT AUTO_INCREMENT PRIMARY KEY,
    organization_id   INT NOT NULL,
    name              VARCHAR(100) NOT NULL,
    category          VARCHAR(60),
    serial_no         VARCHAR(60) NOT NULL UNIQUE,
    purchase_date     DATE,
    status            ENUM('OPERATIONAL','UNDER_MAINTENANCE','OUT_OF_SERVICE','RETIRED')
                      NOT NULL DEFAULT 'OPERATIONAL',
    last_service_date DATE NULL,
    CONSTRAINT fk_equipment_org FOREIGN KEY (organization_id)
        REFERENCES organization(organization_id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 8. TRAINING_SESSION  (personal-training appointment)
-- ----------------------------------------------------------------------------
CREATE TABLE training_session (
    session_id       INT AUTO_INCREMENT PRIMARY KEY,
    trainer_user_id  INT NOT NULL,
    member_user_id   INT NOT NULL,
    session_date     DATETIME NOT NULL,
    duration_minutes INT NOT NULL DEFAULT 60,
    focus_area       VARCHAR(80),
    status           ENUM('SCHEDULED','COMPLETED','CANCELLED','NO_SHOW')
                     NOT NULL DEFAULT 'SCHEDULED',
    notes            VARCHAR(500),
    CONSTRAINT fk_session_trainer FOREIGN KEY (trainer_user_id)
        REFERENCES user_account(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_session_member FOREIGN KEY (member_user_id)
        REFERENCES user_account(user_id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 9. MEDICAL_RECORD  (produced by the HEALTHCARE enterprise for a gym member)
-- ----------------------------------------------------------------------------
CREATE TABLE medical_record (
    record_id        INT AUTO_INCREMENT PRIMARY KEY,
    member_user_id   INT NOT NULL,
    clinician_user_id INT NOT NULL,
    record_type      ENUM('CLEARANCE','PHYSIO_ASSESSMENT') NOT NULL,
    clearance_status ENUM('PENDING','CLEARED','CLEARED_WITH_RESTRICTIONS','NOT_CLEARED')
                     NOT NULL DEFAULT 'PENDING',
    blood_pressure   VARCHAR(20),
    heart_rate       INT,
    height_cm        DECIMAL(5,1),
    weight_kg        DECIMAL(5,1),
    bmi              DECIMAL(5,2),
    diagnosis        VARCHAR(255),
    recommendation   VARCHAR(500),
    record_date      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_record_member FOREIGN KEY (member_user_id)
        REFERENCES user_account(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_record_clinician FOREIGN KEY (clinician_user_id)
        REFERENCES user_account(user_id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 10. WORK_REQUEST  (the communication backbone of the ecosystem)
--     Single-table inheritance: request_type is the discriminator that maps to
--     the WorkRequest subclass hierarchy in the Java model.
-- ----------------------------------------------------------------------------
CREATE TABLE work_request (
    request_id           INT AUTO_INCREMENT PRIMARY KEY,
    request_type         ENUM('MEMBERSHIP','PERSONAL_TRAINING','MEDICAL_CLEARANCE',
                              'PHYSIO_REFERRAL','EQUIPMENT_MAINTENANCE') NOT NULL,
    subject              VARCHAR(150) NOT NULL,
    message              VARCHAR(1000),
    sender_user_id       INT NOT NULL,
    receiver_user_id     INT NULL,              -- NULL while still in the org queue
    sender_org_id        INT NOT NULL,
    receiver_org_id      INT NOT NULL,
    status               ENUM('PENDING','IN_PROGRESS','APPROVED','REJECTED',
                              'COMPLETED','CANCELLED') NOT NULL DEFAULT 'PENDING',
    priority             ENUM('LOW','MEDIUM','HIGH','URGENT') NOT NULL DEFAULT 'MEDIUM',
    resolution           VARCHAR(1000),
    related_entity_id    INT NULL,              -- plan / equipment / session id
    created_date         DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_date         DATETIME NULL,
    resolved_date        DATETIME NULL,
    CONSTRAINT fk_wr_sender FOREIGN KEY (sender_user_id)
        REFERENCES user_account(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_wr_receiver FOREIGN KEY (receiver_user_id)
        REFERENCES user_account(user_id) ON DELETE SET NULL,
    CONSTRAINT fk_wr_sender_org FOREIGN KEY (sender_org_id)
        REFERENCES organization(organization_id) ON DELETE CASCADE,
    CONSTRAINT fk_wr_receiver_org FOREIGN KEY (receiver_org_id)
        REFERENCES organization(organization_id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE INDEX idx_wr_receiver_org ON work_request (receiver_org_id, status);
CREATE INDEX idx_wr_sender      ON work_request (sender_user_id);

-- ----------------------------------------------------------------------------
-- 11. AUDIT_LOG  (every CRUD operation performed through the application)
-- ----------------------------------------------------------------------------
CREATE TABLE audit_log (
    log_id      INT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(60) NOT NULL,
    action      ENUM('CREATE','READ','UPDATE','DELETE','LOGIN','LOGOUT') NOT NULL,
    entity_name VARCHAR(60),
    entity_id   INT,
    details     VARCHAR(500),
    log_time    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE INDEX idx_audit_time ON audit_log (log_time);
