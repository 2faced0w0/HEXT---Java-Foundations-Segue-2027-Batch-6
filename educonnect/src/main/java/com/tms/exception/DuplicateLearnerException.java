package com.tms.exception;

public class DuplicateLearnerException extends TmsException {
    private final String batchCode;
    private final int learnerId;

    public DuplicateLearnerException(String batchCode, int learnerId) {
        super("learner " + learnerId + " is already in batch " + batchCode);
        this.batchCode = batchCode;
        this.learnerId = learnerId;
    }

    public String getBatchCode() {
        return batchCode;
    }

    public int getLearnerId() {
        return learnerId;
    }
}