USE tms_db;

CREATE TABLE Students (
    StudentID INT AUTO_INCREMENT PRIMARY KEY,
    FirstName VARCHAR(50) NOT NULL,
    LastName VARCHAR(50) NOT NULL,
    Email VARCHAR(100) NOT NULL UNIQUE,
    EnrollmentDate DATE,
    Country VARCHAR(50)
);

CREATE TABLE Instructors (
    InstructorID INT AUTO_INCREMENT PRIMARY KEY,
    FirstName VARCHAR(50) NOT NULL,
    LastName VARCHAR(50) NOT NULL,
    Email VARCHAR(100) NOT NULL UNIQUE,
    ExpertiseArea VARCHAR(80),
    Rating DECIMAL(3,2),
    CONSTRAINT chk_instructor_rating CHECK (Rating IS NULL OR Rating BETWEEN 0 AND 5)
);

CREATE TABLE Courses (
    CourseID INT AUTO_INCREMENT PRIMARY KEY,
    Title VARCHAR(150) NOT NULL,
    InstructorID INT NOT NULL,
    Price DECIMAL(10,2) NOT NULL,
    Level VARCHAR(20) NOT NULL,
    CONSTRAINT chk_course_price CHECK (Price >= 0),
    CONSTRAINT fk_course_instructor FOREIGN KEY (InstructorID)
        REFERENCES Instructors(InstructorID)
);

CREATE TABLE Lessons (
    LessonID INT AUTO_INCREMENT PRIMARY KEY,
    CourseID INT NOT NULL,
    Title VARCHAR(150) NOT NULL,
    SequenceOrder INT NOT NULL,
    DurationMinutes INT NOT NULL,
    CONSTRAINT chk_lesson_sequence CHECK (SequenceOrder > 0),
    CONSTRAINT chk_lesson_duration CHECK (DurationMinutes > 0),
    CONSTRAINT uq_lesson_order UNIQUE (CourseID, SequenceOrder),
    CONSTRAINT fk_lesson_course FOREIGN KEY (CourseID)
        REFERENCES Courses(CourseID)
);

CREATE TABLE Batches (
    BatchID INT AUTO_INCREMENT PRIMARY KEY,
    BatchCode VARCHAR(50) NOT NULL UNIQUE,
    CourseID INT NOT NULL,
    Capacity INT NOT NULL,
    StartDate DATE,
    EndDate DATE,
    CONSTRAINT chk_batch_capacity CHECK (Capacity > 0),
    CONSTRAINT chk_batch_dates CHECK (EndDate IS NULL OR StartDate IS NULL OR EndDate >= StartDate),
    CONSTRAINT uq_batch_course UNIQUE (BatchID, CourseID),
    CONSTRAINT fk_batch_course FOREIGN KEY (CourseID)
        REFERENCES Courses(CourseID)
);

CREATE TABLE Enrollments (
    EnrollmentID INT AUTO_INCREMENT PRIMARY KEY,
    StudentID INT NOT NULL,
    CourseID INT NOT NULL,
    BatchID INT NOT NULL,
    EnrolledOn DATE NOT NULL,
    ProgressPercent DECIMAL(5,2) NOT NULL DEFAULT 0,
    PaymentStatus VARCHAR(12) NOT NULL DEFAULT 'PENDING',
    CONSTRAINT chk_enrollment_progress CHECK (ProgressPercent BETWEEN 0 AND 100),
    CONSTRAINT chk_payment_status CHECK (PaymentStatus IN ('PENDING', 'CONFIRMED')),
    CONSTRAINT uq_student_course UNIQUE (StudentID, CourseID),
    CONSTRAINT fk_enrollment_student FOREIGN KEY (StudentID)
        REFERENCES Students(StudentID),
    CONSTRAINT fk_enrollment_batch_course FOREIGN KEY (BatchID, CourseID)
        REFERENCES Batches(BatchID, CourseID)
);

CREATE TABLE LessonCompletions (
    EnrollmentID INT NOT NULL,
    LessonID INT NOT NULL,
    CompletedOn DATE NOT NULL,
    PRIMARY KEY (EnrollmentID, LessonID),
    CONSTRAINT fk_completion_enrollment FOREIGN KEY (EnrollmentID)
        REFERENCES Enrollments(EnrollmentID),
    CONSTRAINT fk_completion_lesson FOREIGN KEY (LessonID)
        REFERENCES Lessons(LessonID)
);

CREATE TABLE QuizResults (
    ResultID INT AUTO_INCREMENT PRIMARY KEY,
    StudentID INT NOT NULL,
    CourseID INT NOT NULL,
    QuizName VARCHAR(100) NOT NULL,
    Score DECIMAL(5,2) NOT NULL,
    AttemptedOn DATE NOT NULL,
    CONSTRAINT chk_quiz_score CHECK (Score BETWEEN 0 AND 100),
    CONSTRAINT fk_quiz_student FOREIGN KEY (StudentID)
        REFERENCES Students(StudentID),
    CONSTRAINT fk_quiz_course FOREIGN KEY (CourseID)
        REFERENCES Courses(CourseID)
);
