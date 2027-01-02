USE tms_db;
-- JSON/window/CTE 1: instructor attributes and one extracted key.
ALTER TABLE Instructors ADD COLUMN Attributes JSON NULL;
UPDATE Instructors SET Attributes = JSON_OBJECT('timezone', 'Asia/Kolkata') WHERE InstructorID = 1;
SELECT InstructorID, JSON_UNQUOTE(JSON_EXTRACT(Attributes, '$.timezone')) AS Timezone
FROM Instructors;
-- JSON/window/CTE 2: rank Lessons by duration within Course.
SELECT LessonID, CourseID, DurationMinutes,
       ROW_NUMBER() OVER (PARTITION BY CourseID ORDER BY DurationMinutes DESC, LessonID) AS Position
FROM Lessons;
-- JSON/window/CTE 3: Lessons have no date; running quiz-score total by attempt date.
SELECT ResultID, StudentID, AttemptedOn, Score,
       SUM(Score) OVER (PARTITION BY StudentID ORDER BY AttemptedOn, ResultID
                        ROWS UNBOUNDED PRECEDING) AS RunningScore
FROM QuizResults;
-- JSON/window/CTE 4: monthly enrollments including zero-activity months.
WITH RECURSIVE months AS (
    SELECT DATE('2026-01-01') AS month_start
    UNION ALL
    SELECT DATE_ADD(month_start, INTERVAL 1 MONTH) FROM months
    WHERE month_start < '2026-12-01'
)
SELECT DATE_FORMAT(m.month_start, '%Y-%m') AS YearMonth,
       COUNT(e.EnrollmentID) AS Enrollments
FROM months m LEFT JOIN Enrollments e
ON e.EnrolledOn >= m.month_start AND e.EnrolledOn < DATE_ADD(m.month_start, INTERVAL 1 MONTH)
GROUP BY m.month_start ORDER BY m.month_start;
-- JSON/window/CTE 5: top three Lessons by duration in each Course.
WITH ranked AS (
    SELECT l.*, RANK() OVER (PARTITION BY CourseID
                            ORDER BY DurationMinutes DESC) AS Position
    FROM Lessons l
)
SELECT * FROM ranked WHERE Position <= 3 ORDER BY CourseID, Position, LessonID;
