USE tms_db;

CREATE TABLE Attendance (
    AttendanceID INT AUTO_INCREMENT PRIMARY KEY,
    BatchID INT NOT NULL,
    StudentID INT NOT NULL,
    SessionDate DATE NOT NULL,
    Status VARCHAR(8) NOT NULL,
    CONSTRAINT chk_attendance_status CHECK (Status IN ('PRESENT', 'ABSENT')),
    CONSTRAINT uq_attendance UNIQUE (BatchID, StudentID, SessionDate),
    FOREIGN KEY (BatchID) REFERENCES Batches(BatchID),
    FOREIGN KEY (StudentID) REFERENCES Students(StudentID)
);

CREATE TABLE CounsellingFollowUps (
    FollowUpID INT AUTO_INCREMENT PRIMARY KEY,
    BatchID INT NOT NULL,
    StudentID INT NOT NULL,
    FlaggedOn DATE NOT NULL,
    Reason VARCHAR(100) NOT NULL,
    CONSTRAINT uq_followup UNIQUE (BatchID, StudentID, FlaggedOn),
    FOREIGN KEY (BatchID) REFERENCES Batches(BatchID),
    FOREIGN KEY (StudentID) REFERENCES Students(StudentID)
);

CREATE TABLE EnrollmentAudit (
    AuditID BIGINT AUTO_INCREMENT PRIMARY KEY,
    EnrollmentID INT NOT NULL,
    ActionName VARCHAR(10) NOT NULL,
    ChangedAt DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
);

CREATE OR REPLACE VIEW vw_learner_progress AS
SELECT e.EnrollmentID, e.StudentID, e.CourseID, e.BatchID,
       e.ProgressPercent, e.PaymentStatus,
       COUNT(DISTINCT l.LessonID) AS TotalLessons,
       COUNT(DISTINCT lc.LessonID) AS CompletedLessons
FROM Enrollments e LEFT JOIN Lessons l ON l.CourseID = e.CourseID
LEFT JOIN LessonCompletions lc ON lc.EnrollmentID = e.EnrollmentID AND lc.LessonID = l.LessonID
GROUP BY e.EnrollmentID, e.StudentID, e.CourseID, e.BatchID,
         e.ProgressPercent, e.PaymentStatus;

CREATE OR REPLACE VIEW vw_course_utilization AS
SELECT c.CourseID, c.Title,
       COALESCE((SELECT SUM(b.Capacity) FROM Batches b WHERE b.CourseID = c.CourseID), 0)
           AS TotalSeats,
       (SELECT COUNT(*) FROM Enrollments e WHERE e.CourseID = c.CourseID) AS UsedSeats
FROM Courses c;

CREATE OR REPLACE VIEW vw_trainer_load AS
SELECT i.InstructorID, i.FirstName, i.LastName,
       COUNT(DISTINCT c.CourseID) AS CourseCount,
       COUNT(DISTINCT b.BatchID) AS BatchCount
FROM Instructors i LEFT JOIN Courses c ON c.InstructorID = i.InstructorID
LEFT JOIN Batches b ON b.CourseID = c.CourseID
GROUP BY i.InstructorID, i.FirstName, i.LastName;

DELIMITER //
CREATE TRIGGER trg_seat_check BEFORE INSERT ON Enrollments FOR EACH ROW
BEGIN
    DECLARE seat_limit INT;
    DECLARE seats_used INT;
    SELECT Capacity INTO seat_limit FROM Batches WHERE BatchID = NEW.BatchID FOR UPDATE;
    SELECT COUNT(*) INTO seats_used FROM Enrollments WHERE BatchID = NEW.BatchID;
    IF seats_used >= seat_limit THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'batch is full';
    END IF;
END//

CREATE TRIGGER trg_enrollment_audit AFTER INSERT ON Enrollments FOR EACH ROW
BEGIN
    INSERT INTO EnrollmentAudit (EnrollmentID, ActionName) VALUES (NEW.EnrollmentID, 'INSERT');
END//

CREATE PROCEDURE sp_flag_low_attendance(IN p_batch_id INT, IN p_threshold DECIMAL(5,2))
BEGIN
    DECLARE finished BOOLEAN DEFAULT FALSE;
    DECLARE student_id INT;
    DECLARE attendance_percent DECIMAL(5,2);
    DECLARE student_cursor CURSOR FOR
        SELECT e.StudentID,
               COALESCE(100.0 * SUM(a.Status = 'PRESENT') / NULLIF(COUNT(a.AttendanceID), 0), 0)
        FROM Enrollments e LEFT JOIN Attendance a
        ON a.BatchID = e.BatchID AND a.StudentID = e.StudentID
        WHERE e.BatchID = p_batch_id
        GROUP BY e.StudentID;
    DECLARE CONTINUE HANDLER FOR NOT FOUND SET finished = TRUE;
    OPEN student_cursor;
    read_loop: LOOP
        FETCH student_cursor INTO student_id, attendance_percent;
        IF finished THEN LEAVE read_loop; END IF;
        IF attendance_percent < p_threshold THEN
            INSERT IGNORE INTO CounsellingFollowUps
                (BatchID, StudentID, FlaggedOn, Reason)
            VALUES (p_batch_id, student_id, CURRENT_DATE(), 'low attendance');
        END IF;
    END LOOP;
    CLOSE student_cursor;
END//
DELIMITER ;

INSERT INTO Attendance (BatchID, StudentID, SessionDate, Status)
SELECT e.BatchID, e.StudentID, '2026-02-20',
       CASE WHEN e.StudentID % 2 = 0 THEN 'PRESENT' ELSE 'ABSENT' END
FROM Enrollments e WHERE e.EnrollmentID <= 10;
