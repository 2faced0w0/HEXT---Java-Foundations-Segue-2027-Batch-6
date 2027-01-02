package com.tms.exception;

public final class PaymentNotConfirmedException extends TmsException {
    private final int enrollmentId;
    public PaymentNotConfirmedException(int enrollmentId) {
        super("payment not confirmed for enrollment " + enrollmentId);
        this.enrollmentId = enrollmentId;
    }
    public int getEnrollmentId() { return enrollmentId; }
}
