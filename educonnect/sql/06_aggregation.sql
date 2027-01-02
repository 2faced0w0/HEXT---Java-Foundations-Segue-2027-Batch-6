USE tms_db;
-- Aggregation 1: related lesson count per Student through enrollment.
SELECT s.StudentID, COUNT(DISTINCT l.LessonID) AS LessonCount
FROM Students s LEFT JOIN Enrollments e ON e.StudentID = s.StudentID
LEFT JOIN Lessons l ON l.CourseID = e.CourseID
GROUP BY s.StudentID;
-- Aggregation 2: total Lesson duration by Course.
SELECT CourseID, SUM(DurationMinutes) AS TotalMinutes FROM Lessons GROUP BY CourseID;
-- Aggregation 3: average Lesson duration by Course level.
SELECT c.Level, AVG(l.DurationMinutes) AS AverageMinutes
FROM Courses c JOIN Lessons l ON l.CourseID = c.CourseID GROUP BY c.Level;
-- Aggregation 4: Lessons have no date; use related QuizResults.AttemptedOn.
SELECT MIN(AttemptedOn) AS FirstAttempt, MAX(AttemptedOn) AS LastAttempt FROM QuizResults;
-- Aggregation 5: Courses whose lessons exceed the threshold duration.
SET @minimum_minutes = 30;
SELECT CourseID, SUM(DurationMinutes) AS TotalMinutes
FROM Lessons GROUP BY CourseID HAVING SUM(DurationMinutes) > @minimum_minutes;
-- Aggregation 6: summary per Student; count unique lessons to avoid repeated enrollments.
SELECT s.StudentID,
       (SELECT COUNT(DISTINCT l.LessonID) FROM Enrollments e
        JOIN Lessons l ON l.CourseID = e.CourseID WHERE e.StudentID = s.StudentID) AS LessonsAvailable,
       (SELECT COALESCE(SUM(c.Price), 0) FROM Enrollments e
        JOIN Courses c ON c.CourseID = e.CourseID WHERE e.StudentID = s.StudentID)
           AS ListedCoursePriceTotal
FROM Students s ORDER BY s.StudentID;
