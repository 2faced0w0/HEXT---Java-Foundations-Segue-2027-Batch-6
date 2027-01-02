USE tms_db;
-- Joins 1: Students connect to Lessons through Enrollments and Courses.
SELECT s.StudentID, s.FirstName, l.LessonID, l.Title AS LessonTitle
FROM Students s JOIN Enrollments e ON e.StudentID = s.StudentID
JOIN Lessons l ON l.CourseID = e.CourseID;
-- Joins 2: retain Students with no enrollment or lesson.
SELECT s.StudentID, s.FirstName, l.LessonID
FROM Students s LEFT JOIN Enrollments e ON e.StudentID = s.StudentID
LEFT JOIN Lessons l ON l.CourseID = e.CourseID;
-- Joins 3: RIGHT JOIN retains every Lesson, even without an enrollment.
SELECT l.LessonID, s.StudentID, s.FirstName
FROM Students s JOIN Enrollments e ON e.StudentID = s.StudentID
RIGHT JOIN Lessons l ON l.CourseID = e.CourseID;
-- Joins 4: Students, Courses and Lessons via Enrollment.
SELECT s.StudentID, c.CourseID, c.Title AS CourseTitle, l.Title AS LessonTitle
FROM Students s JOIN Enrollments e ON e.StudentID = s.StudentID
JOIN Courses c ON c.CourseID = e.CourseID
JOIN Lessons l ON l.CourseID = c.CourseID;
-- Joins 5: detect lesson pairs with duplicate titles in one course.
SELECT a.CourseID, a.LessonID AS FirstLesson, b.LessonID AS SecondLesson
FROM Lessons a JOIN Lessons b ON b.CourseID = a.CourseID
AND b.LessonID > a.LessonID AND b.Title = a.Title;
