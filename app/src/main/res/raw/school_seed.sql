CREATE TABLE IF NOT EXISTS lecturers (
    lecturer_id INTEGER PRIMARY KEY,
    lecturer_name TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS courses (
    code TEXT PRIMARY KEY,
    title TEXT NOT NULL,
    credit INTEGER,
    lecturer_id INTEGER
);

INSERT OR REPLACE INTO lecturers
(lecturer_id, lecturer_name)
VALUES (1, 'Dr Ahmad');

INSERT OR REPLACE INTO lecturers
(lecturer_id, lecturer_name)
VALUES (2, 'Dr Siti');

INSERT OR REPLACE INTO lecturers
(lecturer_id, lecturer_name)
VALUES (3, 'Mr Daniel');

INSERT OR REPLACE INTO courses
(code, title, credit, lecturer_id)
VALUES ('MOB101', 'Mobile Programming', 3, 1);

INSERT OR REPLACE INTO courses
(code, title, credit, lecturer_id)
VALUES ('WEB101', 'Web Programming', 3, 2);

INSERT OR REPLACE INTO courses
(code, title, credit, lecturer_id)
VALUES ('PRJ401', 'Final Year Project', 6, 1);

INSERT OR REPLACE INTO courses
(code, title, credit, lecturer_id)
VALUES ('DBS201', 'Database Systems', 3, 3);

INSERT OR REPLACE INTO courses
(code, title, credit, lecturer_id)
VALUES ('NET301', 'Computer Networks', 3, 2);
