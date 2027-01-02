package com.tms.model;

import com.tms.util.Guard;
import java.time.LocalDate;
import java.util.Objects;

public final class Enrollment {
    private final int enrollmentId;
    private final Learner learner;
    private final Course course;
    private final LocalDate enrolledOn;
    private double progressPercent;
    private PaymentStatus paymentStatus;

    public Enrollment(int enrollmentId, Learner learner, Course course, LocalDate enrolledOn,
                      double progressPercent, PaymentStatus paymentStatus) {
        this.enrollmentId = Guard.requiredPositive(enrollmentId, "enrollmentId");
        this.learner = Objects.requireNonNull(learner);
        this.course = Objects.requireNonNull(course);
        this.enrolledOn = Objects.requireNonNull(enrolledOn);
        this.progressPercent = Guard.requireRange(progressPercent, 0, 100, "progressPercent");
        this.paymentStatus = Objects.requireNonNull(paymentStatus);
    }

    public int getEnrollmentId() { return enrollmentId; }
    public Learner getLearner() { return learner; }
    public Course getCourse() { return course; }
    public LocalDate getEnrolledOn() { return enrolledOn; }
    public double getProgressPercent() { return progressPercent; }
    public PaymentStatus getPaymentStatus() { return paymentStatus; }
    public void updateProgress(double percent) {
        progressPercent = Guard.requireRange(percent, 0, 100, "progressPercent");
    }
    public void confirmPayment() { paymentStatus = PaymentStatus.CONFIRMED; }
    public boolean isComplete() { return progressPercent == 100; }
    public EnrollmentStatus status() { return EnrollmentStatus.fromProgress(progressPercent); }
}
