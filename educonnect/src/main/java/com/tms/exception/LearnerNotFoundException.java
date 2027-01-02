package com.tms.exception;

public class LearnerNotFoundException extends TmsException {
    private final int learnerId;

    public LearnerNotFoundException(int learnerId) {
        super("no learner with id " + learnerId);
        this.learnerId = learnerId;
    }

    public int getLearnerId() {
        return learnerId;
    }
}