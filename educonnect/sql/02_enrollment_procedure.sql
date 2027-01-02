USE tms_db;
DELIMITER //
CREATE PROCEDURE sp_enroll_learner(
    IN p_student_id INT,
    IN p_batch_id INT,
    OUT p_enrollment_id INT
)
BEGIN
    DECLARE v_course_id INT DEFAULT NULL;
    DECLARE v_capacity INT DEFAULT NULL;
    DECLARE v_used INT DEFAULT 0;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    SET p_enrollment_id = NULL;
    START TRANSACTION;
    SELECT CourseID, Capacity INTO v_course_id, v_capacity
      FROM Batches WHERE BatchID = p_batch_id FOR UPDATE;

    IF v_course_id IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'batch not found';
    END IF;
    IF NOT EXISTS (SELECT 1 FROM Students WHERE StudentID = p_student_id) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'student not found';
    END IF;
    IF NOT EXISTS (SELECT 1 FROM Lessons WHERE CourseID = v_course_id) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'course has no lessons';
    END IF;

    SELECT COUNT(*) INTO v_used FROM Enrollments WHERE BatchID = p_batch_id;
    IF v_used >= v_capacity THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'batch is full';
    END IF;

    INSERT INTO Enrollments
        (StudentID, CourseID, BatchID, EnrolledOn, ProgressPercent, PaymentStatus)
    VALUES (p_student_id, v_course_id, p_batch_id, CURRENT_DATE(), 0, 'PENDING');
    SET p_enrollment_id = LAST_INSERT_ID();
    COMMIT;
END//
DELIMITER ;
