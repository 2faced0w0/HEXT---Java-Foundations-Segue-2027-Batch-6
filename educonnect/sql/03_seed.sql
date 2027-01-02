USE tms_db;

-- Run once against the empty schema. IDs 1..10 are intentional synthetic fixtures.
CREATE TEMPORARY TABLE SeedNumbers (n INT PRIMARY KEY);
INSERT INTO SeedNumbers (n) VALUES (1),(2),(3),(4),(5),(6),(7),(8),(9),(10);

INSERT INTO Students (FirstName, LastName, Email, EnrollmentDate, Country)
SELECT ELT(n, 'Asha', 'Bela', 'Charu', 'Dev', 'Esha', 'Farhan', 'Gita', 'Hari', 'Ira', 'Jatin'),
       ELT(n, 'Sen', 'Iyer', 'Das', 'Shah', 'Roy', 'Ali', 'Nair', 'Rao', 'Kapoor', 'Patel'),
       CONCAT('learner', n, '@example.test'),
       DATE_ADD('2026-01-01', INTERVAL n DAY), 'IN'
FROM SeedNumbers ORDER BY n;

INSERT INTO Instructors (FirstName, LastName, Email, ExpertiseArea, Rating)
SELECT ELT(n, 'Meera', 'Kabir', 'Nisha', 'Arun', 'Priya', 'Rohan', 'Sana', 'Vikram', 'Leena', 'Aditya'),
       ELT(n, 'Rao', 'Sethi', 'Menon', 'Bose', 'Jain', 'Khan', 'Dutta', 'Singh', 'Pillai', 'Mehta'),
       CONCAT('trainer', n, '@example.test'),
       'Java', LEAST(5.00, 3.00 + n * 0.10)
FROM SeedNumbers ORDER BY n;

INSERT INTO Courses (Title, InstructorID, Price, Level)
SELECT ELT(n, 'Java Foundations', 'SQL Essentials', 'Object-Oriented Design',
           'Collections in Practice', 'Java Streams', 'JDBC Fundamentals',
           'Debugging Java', 'Concurrent Java', 'Data Modeling', 'Application Design'),
       n, 1000.00 * n,
       CASE WHEN n <= 4 THEN 'BEGINNER' WHEN n <= 7 THEN 'INTERMEDIATE' ELSE 'ADVANCED' END
FROM SeedNumbers ORDER BY n;

INSERT INTO Lessons (CourseID, Title, SequenceOrder, DurationMinutes)
SELECT n, ELT(n, 'Variables and Types', 'SELECT and Filtering', 'Classes and Objects',
              'Lists and Maps', 'Stream Pipelines', 'Prepared Statements',
              'Breakpoints and Stack Traces', 'Executor Tasks', 'Keys and Relationships',
              'Layered Design'), 1, 30 + n
FROM SeedNumbers ORDER BY n;

INSERT INTO Batches (BatchCode, CourseID, Capacity, StartDate, EndDate)
SELECT CONCAT('B', n), n, 2, '2026-02-01', '2026-03-01'
FROM SeedNumbers ORDER BY n;

INSERT INTO Enrollments
    (StudentID, CourseID, BatchID, EnrolledOn, ProgressPercent, PaymentStatus)
SELECT n, n, n, DATE_ADD('2026-02-01', INTERVAL n DAY), 100.00, 'CONFIRMED'
FROM SeedNumbers ORDER BY n;

INSERT INTO LessonCompletions (EnrollmentID, LessonID, CompletedOn)
SELECT n, n, DATE_ADD('2026-02-10', INTERVAL n DAY)
FROM SeedNumbers ORDER BY n;

INSERT INTO QuizResults (StudentID, CourseID, QuizName, Score, AttemptedOn)
SELECT n, n, 'Final quiz', 50.00 + n * 4.00,
       DATE_ADD('2026-02-15', INTERVAL n DAY)
FROM SeedNumbers ORDER BY n;

-- Five additional pending enrollments provide at-risk and full-batch fixtures.
INSERT INTO Enrollments
    (StudentID, CourseID, BatchID, EnrolledOn, ProgressPercent, PaymentStatus)
SELECT n, n + 1, n + 1, '2026-03-02', 0.00, 'PENDING'
FROM SeedNumbers WHERE n <= 5 ORDER BY n;

DROP TEMPORARY TABLE SeedNumbers;
