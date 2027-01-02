package com.tms.dao;

public enum EntityTable {
    STUDENTS("Students", "StudentID", "FirstName", "LastName", "Email", "EnrollmentDate", "Country"),
    INSTRUCTORS("Instructors", "InstructorID", "FirstName", "LastName", "Email", "ExpertiseArea", "Rating"),
    COURSES("Courses", "CourseID", "Title", "InstructorID", "Price", "Level"),
    LESSONS("Lessons", "LessonID", "CourseID", "Title", "SequenceOrder", "DurationMinutes"),
    BATCHES("Batches", "BatchID", "BatchCode", "CourseID", "Capacity", "StartDate", "EndDate"),
    ENROLLMENTS("Enrollments", "EnrollmentID", "StudentID", "CourseID", "BatchID", "EnrolledOn", "ProgressPercent", "PaymentStatus"),
    QUIZ_RESULTS("QuizResults", "ResultID", "StudentID", "CourseID", "QuizName", "Score", "AttemptedOn");

    private final String sqlName;
    private final String idColumn;
    private final String[] columns;

    EntityTable(String sqlName, String idColumn, String... columns) {
        this.sqlName = sqlName;
        this.idColumn = idColumn;
        this.columns = columns;
    }

    public String sqlName() { return sqlName; }
    public String idColumn() { return idColumn; }
    public String[] columns() { return columns.clone(); }
}
