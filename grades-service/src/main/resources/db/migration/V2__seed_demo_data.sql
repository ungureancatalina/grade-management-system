-- Demo data, so the application has something to show right after startup.
-- Remove this migration if you want to start from an empty database.

INSERT INTO students (first_name, last_name, email, registration_number, study_year) VALUES
    ('Catalina', 'Ungurean', 'catalina.ungurean@student.ro', 'SDI2026001', 1),
    ('Andrei',   'Popescu',  'andrei.popescu@student.ro',   'SDI2026002', 1),
    ('Maria',    'Ionescu',  'maria.ionescu@student.ro',     'SDI2026003', 2),
    ('Radu',     'Dumitru',  'radu.dumitru@student.ro',      'SDI2026004', 2),
    ('Elena',    'Marin',    'elena.marin@student.ro',       'SDI2026005', 3);

INSERT INTO subjects (code, name, teacher, credits, semester) VALUES
    ('TPJAD', 'Java Technologies for Distributed Applications', 'Ioan Badarinza', 6, 1),
    ('AEI',   'Advanced Enterprise Integration',                'Mihai Stancu',   5, 1),
    ('CMES',  'Cyber Physical and Embedded Systems',            'Ana Radu',       5, 1),
    ('DM',    'Data Mining',                                    'Paul Georgescu', 6, 2),
    ('MAC',   'Mobile and Cloud Applications',                  'Irina Toma',     5, 2);

INSERT INTO grades (student_id, subject_id, grade_value, exam_date, observations) VALUES
    (1, 1, 10, DATE '2026-02-05', 'Project presented with the whole team'),
    (1, 2,  9, DATE '2026-02-08', NULL),
    (1, 3,  8, DATE '2026-02-11', NULL),
    (2, 1,  8, DATE '2026-02-05', NULL),
    (2, 2,  7, DATE '2026-02-08', 'Retake of the first exam'),
    (3, 1,  9, DATE '2026-02-06', NULL),
    (3, 4, 10, DATE '2026-06-20', NULL),
    (4, 4,  6, DATE '2026-06-20', NULL),
    (4, 5,  4, DATE '2026-06-24', 'Did not finish the practical part'),
    (5, 5,  9, DATE '2026-06-24', NULL);
