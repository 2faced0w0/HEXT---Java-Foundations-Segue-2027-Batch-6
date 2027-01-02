package com.tms.service;

import com.tms.dao.EntityTable;
import com.tms.dao.IEduConnectRepository;
import com.tms.exception.CertificateEligibilityException;
import com.tms.exception.CourseNotFoundException;
import com.tms.exception.DataAccessException;
import com.tms.exception.InvalidEnrollmentException;
import com.tms.exception.InvalidQuizScoreException;
import com.tms.exception.LessonSequenceException;
import com.tms.exception.PaymentNotConfirmedException;
import com.tms.exception.TmsException;

import javax.sql.DataSource;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.Map;
import java.util.Objects;

public final class EduConnectService {
    private final IEduConnectRepository repository;
    private final DataSource source;

    public EduConnectService(IEduConnectRepository repository, DataSource source) {
        this.repository = Objects.requireNonNull(repository);
        this.source = Objects.requireNonNull(source);
    }

    public int enroll(int studentId, int batchId) {
        positive(studentId, "studentId");
        positive(batchId, "batchId");
        Map<String, Object> batch = repository.find(EntityTable.BATCHES, batchId)
                .orElseThrow(() -> new TmsException("batch not found: " + batchId));
        int courseId = ((Number) batch.get("CourseID")).intValue();
        repository.findLearnerById(studentId)
                .orElseThrow(() -> new TmsException("student not found: " + studentId));
        try (Connection connection = source.getConnection();
             CallableStatement call = connection.prepareCall("{call sp_enroll_learner(?, ?, ?)}")) {
            call.setInt(1, studentId);
            call.setInt(2, batchId);
            call.registerOutParameter(3, Types.INTEGER);
            call.execute();
            return call.getInt(3);
        } catch (SQLException cause) {
            if ("45000".equals(cause.getSQLState()) || "23000".equals(cause.getSQLState())) {
                throw new InvalidEnrollmentException(studentId, courseId, cause.getMessage(), cause);
            }
            throw new DataAccessException("enroll", cause);
        }
    }

    public void confirmPayment(int enrollmentId) {
        positive(enrollmentId, "enrollmentId");
        if (!repository.update(EntityTable.ENROLLMENTS, enrollmentId,
                Map.of("PaymentStatus", "CONFIRMED"))) {
            throw new TmsException("enrollment not found: " + enrollmentId);
        }
    }

    public void grantAccess(int enrollmentId) {
        positive(enrollmentId, "enrollmentId");
        Map<String, Object> enrollment = repository.find(EntityTable.ENROLLMENTS, enrollmentId)
                .orElseThrow(() -> new TmsException("enrollment not found: " + enrollmentId));
        if (!"CONFIRMED".equals(enrollment.get("PaymentStatus"))) {
            throw new PaymentNotConfirmedException(enrollmentId);
        }
    }

    public int addLesson(int courseId, String title, int order, int durationMinutes) {
        positive(courseId, "courseId");
        positive(order, "order");
        positive(durationMinutes, "durationMinutes");
        if (title == null || title.isBlank()) throw new IllegalArgumentException("title is blank");
        repository.find(EntityTable.COURSES, courseId)
                .orElseThrow(() -> new CourseNotFoundException(courseId));
        String check = "SELECT 1 FROM Lessons WHERE CourseID = ? AND SequenceOrder = ?";
        try (Connection connection = source.getConnection();
             PreparedStatement statement = connection.prepareStatement(check)) {
            statement.setInt(1, courseId);
            statement.setInt(2, order);
            try (ResultSet rows = statement.executeQuery()) {
                if (rows.next()) throw new LessonSequenceException(courseId, order);
            }
        } catch (SQLException cause) {
            throw new DataAccessException("check lesson order", cause);
        }
        try {
            return repository.create(EntityTable.LESSONS, Map.of(
                    "CourseID", courseId, "Title", title.strip(),
                    "SequenceOrder", order, "DurationMinutes", durationMinutes));
        } catch (DataAccessException failure) {
            if (failure.getCause() instanceof SQLException sql && sql.getErrorCode() == 1062) {
                throw new LessonSequenceException(courseId, order, sql);
            }
            throw failure;
        }
    }

    public int recordQuiz(int studentId, int courseId, String quizName, double score,
                          LocalDate attemptedOn) {
        positive(studentId, "studentId");
        positive(courseId, "courseId");
        if (!(score >= 0 && score <= 100)) throw new InvalidQuizScoreException(score);
        if (quizName == null || quizName.isBlank() || attemptedOn == null) {
            throw new IllegalArgumentException("quiz name and attempt date are required");
        }
        String access = "SELECT EnrollmentID, PaymentStatus FROM Enrollments "
                + "WHERE StudentID = ? AND CourseID = ?";
        try (Connection connection = source.getConnection();
             PreparedStatement statement = connection.prepareStatement(access)) {
            statement.setInt(1, studentId);
            statement.setInt(2, courseId);
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) throw new InvalidEnrollmentException(studentId, courseId, "not enrolled");
                if (!"CONFIRMED".equals(rows.getString("PaymentStatus"))) {
                    throw new PaymentNotConfirmedException(rows.getInt("EnrollmentID"));
                }
            }
        } catch (SQLException cause) {
            throw new DataAccessException("check quiz access", cause);
        }
        return repository.create(EntityTable.QUIZ_RESULTS, Map.of(
                "StudentID", studentId, "CourseID", courseId, "QuizName", quizName.strip(),
                "Score", score, "AttemptedOn", Date.valueOf(attemptedOn)));
    }

    public double completeLesson(int enrollmentId, int lessonId, LocalDate completedOn) {
        positive(enrollmentId, "enrollmentId");
        positive(lessonId, "lessonId");
        Objects.requireNonNull(completedOn, "completedOn");
        try (Connection connection = source.getConnection()) {
            connection.setAutoCommit(false);
            try {
                int courseId;
                String status;
                try (PreparedStatement statement = connection.prepareStatement(
                        "SELECT CourseID, PaymentStatus FROM Enrollments WHERE EnrollmentID = ? FOR UPDATE")) {
                    statement.setInt(1, enrollmentId);
                    try (ResultSet rows = statement.executeQuery()) {
                        if (!rows.next()) throw new TmsException("enrollment not found: " + enrollmentId);
                        courseId = rows.getInt(1);
                        status = rows.getString(2);
                    }
                }
                if (!"CONFIRMED".equals(status)) throw new PaymentNotConfirmedException(enrollmentId);
                try (PreparedStatement statement = connection.prepareStatement(
                        "SELECT 1 FROM Lessons WHERE LessonID = ? AND CourseID = ?")) {
                    statement.setInt(1, lessonId);
                    statement.setInt(2, courseId);
                    try (ResultSet rows = statement.executeQuery()) {
                        if (!rows.next()) throw new TmsException("lesson does not belong to enrollment course");
                    }
                }
                try (PreparedStatement statement = connection.prepareStatement(
                        "INSERT INTO LessonCompletions (EnrollmentID, LessonID, CompletedOn) VALUES (?, ?, ?)")) {
                    statement.setInt(1, enrollmentId);
                    statement.setInt(2, lessonId);
                    statement.setDate(3, Date.valueOf(completedOn));
                    statement.executeUpdate();
                }
                double progress;
                try (PreparedStatement statement = connection.prepareStatement(
                        "SELECT 100.0 * COUNT(lc.LessonID) / COUNT(l.LessonID) "
                      + "FROM Lessons l LEFT JOIN LessonCompletions lc ON lc.LessonID = l.LessonID "
                      + "AND lc.EnrollmentID = ? WHERE l.CourseID = ?")) {
                    statement.setInt(1, enrollmentId);
                    statement.setInt(2, courseId);
                    try (ResultSet rows = statement.executeQuery()) {
                        rows.next();
                        progress = rows.getDouble(1);
                    }
                }
                try (PreparedStatement statement = connection.prepareStatement(
                        "UPDATE Enrollments SET ProgressPercent = ? WHERE EnrollmentID = ?")) {
                    statement.setDouble(1, progress);
                    statement.setInt(2, enrollmentId);
                    statement.executeUpdate();
                }
                connection.commit();
                return progress;
            } catch (SQLException | RuntimeException failure) {
                try { connection.rollback(); } catch (SQLException rollback) { failure.addSuppressed(rollback); }
                if (failure instanceof SQLException sql) throw new DataAccessException("complete lesson", sql);
                throw failure;
            }
        } catch (SQLException cause) {
            throw new DataAccessException("complete lesson", cause);
        }
    }

    public String certificate(int enrollmentId) {
        positive(enrollmentId, "enrollmentId");
        String sql = "SELECT e.StudentID, e.CourseID, e.PaymentStatus, e.ProgressPercent, "
                + "(SELECT COUNT(*) FROM Lessons l WHERE l.CourseID = e.CourseID) AS total, "
                + "(SELECT COUNT(*) FROM LessonCompletions lc JOIN Lessons l ON l.LessonID = lc.LessonID "
                + "WHERE lc.EnrollmentID = e.EnrollmentID AND l.CourseID = e.CourseID) AS done "
                + "FROM Enrollments e WHERE e.EnrollmentID = ?";
        try (Connection connection = source.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, enrollmentId);
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) throw new TmsException("enrollment not found: " + enrollmentId);
                if (!"CONFIRMED".equals(rows.getString("PaymentStatus")))
                    throw new CertificateEligibilityException(enrollmentId, "payment is pending");
                if (rows.getDouble("ProgressPercent") < 100)
                    throw new CertificateEligibilityException(enrollmentId, "progress below 100%");
                int total = rows.getInt("total");
                if (total == 0 || rows.getInt("done") != total)
                    throw new CertificateEligibilityException(enrollmentId, "not every lesson is complete");
                return "Certificate eligible: student " + rows.getInt("StudentID")
                        + ", course " + rows.getInt("CourseID");
            }
        } catch (SQLException cause) {
            throw new DataAccessException("certificate check", cause);
        }
    }

    private static int positive(int value, String field) {
        if (value <= 0) throw new IllegalArgumentException(field + " must be positive");
        return value;
    }
}
