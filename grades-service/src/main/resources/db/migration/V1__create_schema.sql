-- Initial schema of the grade management system.
-- Flyway runs this once, before Hibernate validates the entity mappings.

CREATE TABLE students (
    id                  BIGSERIAL    PRIMARY KEY,
    first_name          VARCHAR(80)  NOT NULL,
    last_name           VARCHAR(80)  NOT NULL,
    email               VARCHAR(160) NOT NULL UNIQUE,
    registration_number VARCHAR(20)  NOT NULL UNIQUE,
    study_year          INTEGER      NOT NULL CHECK (study_year BETWEEN 1 AND 6)
);

CREATE TABLE subjects (
    id       BIGSERIAL    PRIMARY KEY,
    code     VARCHAR(20)  NOT NULL UNIQUE,
    name     VARCHAR(160) NOT NULL,
    teacher  VARCHAR(160) NOT NULL,
    credits  INTEGER      NOT NULL CHECK (credits BETWEEN 1 AND 30),
    semester INTEGER      NOT NULL CHECK (semester IN (1, 2))
);

CREATE TABLE grades (
    id           BIGSERIAL    PRIMARY KEY,
    student_id   BIGINT       NOT NULL REFERENCES students (id) ON DELETE CASCADE,
    subject_id   BIGINT       NOT NULL REFERENCES subjects (id) ON DELETE CASCADE,
    grade_value  INTEGER      NOT NULL CHECK (grade_value BETWEEN 1 AND 10),
    exam_date    DATE         NOT NULL,
    observations VARCHAR(255),
    -- One mark per student and subject, enforced by the database as well as
    -- by the service layer
    CONSTRAINT uq_grade_student_subject UNIQUE (student_id, subject_id)
);

-- Indexes for the two filters the user interface uses most
CREATE INDEX idx_grades_student ON grades (student_id);
CREATE INDEX idx_grades_subject ON grades (subject_id);
CREATE INDEX idx_students_last_name ON students (lower(last_name));
