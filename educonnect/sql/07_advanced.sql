USE tms_db;
-- Advanced 1: Students with no enrollment in a course that has Lessons.
SELECT s.* FROM Students s WHERE NOT EXISTS (
    SELECT 1 FROM Enrollments e JOIN Lessons l ON l.CourseID = e.CourseID
    WHERE e.StudentID = s.StudentID);
-- Advanced 2: Lessons have no date; use most recent QuizResult per Student.
SELECT s.StudentID, q.ResultID, q.AttemptedOn
FROM Students s LEFT JOIN QuizResults q ON q.StudentID = s.StudentID
AND q.AttemptedOn = (SELECT MAX(q2.AttemptedOn) FROM QuizResults q2
                     WHERE q2.StudentID = s.StudentID);
-- Advanced 3: reporting view across Students, Enrollments and Lessons.
CREATE OR REPLACE VIEW vw_student_lesson_summary AS
SELECT s.StudentID, s.FirstName, e.EnrollmentID, e.CourseID,
       COUNT(DISTINCT l.LessonID) AS AvailableLessons,
       COUNT(DISTINCT lc.LessonID) AS CompletedLessons
FROM Students s LEFT JOIN Enrollments e ON e.StudentID = s.StudentID
LEFT JOIN Lessons l ON l.CourseID = e.CourseID
LEFT JOIN LessonCompletions lc ON lc.EnrollmentID = e.EnrollmentID AND lc.LessonID = l.LessonID
GROUP BY s.StudentID, s.FirstName, e.EnrollmentID, e.CourseID;
SELECT * FROM vw_student_lesson_summary ORDER BY StudentID, EnrollmentID;
-- Advanced 4: stored procedure for a Student's related Lessons.
DELIMITER //
CREATE PROCEDURE sp_student_lessons(IN p_student_id INT)
BEGIN
    SELECT DISTINCT l.* FROM Enrollments e JOIN Lessons l ON l.CourseID = e.CourseID
    WHERE e.StudentID = p_student_id ORDER BY l.CourseID, l.SequenceOrder;
END//
DELIMITER ;
CALL sp_student_lessons(1);
-- Advanced 5: Lessons have no date/amount; use enrollment date and Course price.
DELIMITER //
CREATE FUNCTION fn_course_revenue(p_from DATE, p_to DATE)
RETURNS DECIMAL(15,2) READS SQL DATA
BEGIN
    DECLARE total DECIMAL(15,2);
    SELECT COALESCE(SUM(c.Price), 0) INTO total
    FROM Enrollments e JOIN Courses c ON c.CourseID = e.CourseID
    WHERE e.EnrolledOn BETWEEN p_from AND p_to AND e.PaymentStatus = 'CONFIRMED';
    RETURN total;
END//
DELIMITER ;
SELECT fn_course_revenue('2026-02-01', '2026-12-31') AS ConfirmedRevenue;
-- Advanced 6: deliberate denormalized Student lesson summary for trigger exercise.
ALTER TABLE Students ADD COLUMN AvailableLessonCount INT NOT NULL DEFAULT 0;
UPDATE Students s SET AvailableLessonCount = (
    SELECT COUNT(DISTINCT l.LessonID) FROM Enrollments e
    JOIN Lessons l ON l.CourseID = e.CourseID WHERE e.StudentID = s.StudentID);
DELIMITER //
CREATE TRIGGER trg_lesson_student_count AFTER INSERT ON Lessons FOR EACH ROW
BEGIN
    UPDATE Students s SET AvailableLessonCount = AvailableLessonCount + 1
    WHERE EXISTS (SELECT 1 FROM Enrollments e WHERE e.StudentID = s.StudentID
                  AND e.CourseID = NEW.CourseID);
END//
DELIMITER ;
-- Advanced 7: two related writes rollback together on this synthetic fixture.
START TRANSACTION;
UPDATE Students SET Country = 'ZZ' WHERE StudentID = 1;
UPDATE Lessons SET DurationMinutes = DurationMinutes + 1 WHERE LessonID = 1;
SELECT s.Country, l.DurationMinutes FROM Students s JOIN Lessons l ON l.LessonID = 1
WHERE s.StudentID = 1;
ROLLBACK;
-- Advanced 8: Students with a related Lesson above the given duration.
SET @duration_limit = 35;
SELECT s.* FROM Students s WHERE EXISTS (
    SELECT 1 FROM Enrollments e JOIN Lessons l ON l.CourseID = e.CourseID
    WHERE e.StudentID = s.StudentID AND l.DurationMinutes > @duration_limit);
