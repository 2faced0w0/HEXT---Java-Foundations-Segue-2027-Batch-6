package com.tms.exception;

public final class InvalidQuizScoreException extends TmsException {
    private final double score;
    public InvalidQuizScoreException(double score) {
        super("quiz score must be between 0 and 100");
        this.score = score;
    }
    public double getScore() { return score; }
}
