package com.tms.model;

public enum EnrollmentStatus {
    NOT_STARTED, IN_PROGRESS, COMPLETED;

    public static EnrollmentStatus fromProgress(double progress) {
        if (!(progress >= 0 && progress <= 100)) throw new IllegalArgumentException("progress outside 0..100");
        if (progress == 0) return NOT_STARTED;
        if (progress == 100) return COMPLETED;
        return IN_PROGRESS;
    }
}
