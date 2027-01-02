USE tms_db;
-- Basic 1: Students, all columns.
SELECT * FROM Students;
-- Basic 2: Student names ordered by FirstName.
SELECT FirstName, LastName FROM Students ORDER BY FirstName;
-- Basic 3: Student FirstName prefix; replace the variable for another prefix.
SET @prefix = 'L';
SELECT * FROM Students WHERE FirstName LIKE CONCAT(@prefix, '%');
-- Basic 4: Lessons have no date; use related enrollment date.
SET @from_date = '2026-02-01'; SET @to_date = '2026-02-28';
SELECT DISTINCT l.* FROM Lessons l JOIN Enrollments e ON e.CourseID = l.CourseID
WHERE e.EnrolledOn BETWEEN @from_date AND @to_date;
-- Basic 5: insert Student, then roll back this demonstration row.
START TRANSACTION;
INSERT INTO Students (FirstName, LastName, Email, EnrollmentDate, Country)
VALUES ('Temporary', 'Student', 'temporary@example.test', CURRENT_DATE(), 'IN');
SELECT * FROM Students WHERE StudentID = LAST_INSERT_ID();
ROLLBACK;
-- Basic 6: update by primary key, then roll back.
START TRANSACTION;
UPDATE Students SET FirstName = 'Changed' WHERE StudentID = 1;
SELECT StudentID, FirstName FROM Students WHERE StudentID = 1;
ROLLBACK;
-- Basic 7: delete an unreferenced Instructor; referenced ones are protected by FK.
START TRANSACTION;
INSERT INTO Instructors (FirstName, LastName, Email) VALUES ('Temp', 'Trainer', 'temp-trainer@example.test');
SET @new_instructor_id = LAST_INSERT_ID();
DELETE FROM Instructors WHERE InstructorID = @new_instructor_id;
SELECT COUNT(*) AS remaining FROM Instructors WHERE InstructorID = @new_instructor_id;
ROLLBACK;
-- Basic 8: Lessons have no date; order by a related quiz attempt date.
SELECT l.LessonID, l.Title, MAX(q.AttemptedOn) AS MostRecentAttempt
FROM Lessons l LEFT JOIN QuizResults q ON q.CourseID = l.CourseID
GROUP BY l.LessonID, l.Title ORDER BY MostRecentAttempt DESC, l.LessonID;
-- Basic 9: StudentID list supplied as values.
SELECT * FROM Students WHERE StudentID IN (1, 3, 5);
-- Basic 10: Rating is optional in Instructors.
SELECT * FROM Instructors WHERE Rating IS NULL;
SELECT * FROM Instructors WHERE Rating IS NOT NULL;
