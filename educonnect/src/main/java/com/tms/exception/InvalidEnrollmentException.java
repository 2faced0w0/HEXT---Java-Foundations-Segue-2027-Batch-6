package com.tms.exception;

public final class InvalidEnrollmentException extends TmsException {
    public InvalidEnrollmentException(int studentId, int courseId, String reason) {
        super("cannot enroll student " + studentId + " in course " + courseId + ": " + reason);
    }
    public InvalidEnrollmentException(int studentId, int courseId, String reason, Throwable cause) {
        super("cannot enroll student " + studentId + " in course " + courseId + ": " + reason, cause);
    }
}
