package com.tms.exception;

public final class CertificateEligibilityException extends TmsException {
    private final int enrollmentId;
    public CertificateEligibilityException(int enrollmentId, String reason) {
        super("enrollment " + enrollmentId + " is not certificate eligible: " + reason);
        this.enrollmentId = enrollmentId;
    }
    public int getEnrollmentId() { return enrollmentId; }
}
