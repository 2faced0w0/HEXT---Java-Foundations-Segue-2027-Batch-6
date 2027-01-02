package com.tms.model;

import com.tms.exception.InvalidQuizScoreException;
import com.tms.util.Guard;
import java.time.LocalDate;
import java.util.Objects;

public final class QuizResult {
    private final int resultId;
    private final Learner learner;
    private final Course course;
    private final String quizName;
    private final double score;
    private final LocalDate attemptedOn;

    public QuizResult(int resultId, Learner learner, Course course, String quizName,
                      double score, LocalDate attemptedOn) {
        this.resultId = Guard.requiredPositive(resultId, "resultId");
        this.learner = Objects.requireNonNull(learner);
        this.course = Objects.requireNonNull(course);
        this.quizName = Guard.requireText(quizName, "quizName", 100);
        if (!(score >= 0 && score <= 100)) throw new InvalidQuizScoreException(score);
        this.score = score;
        this.attemptedOn = Objects.requireNonNull(attemptedOn);
    }

    public int getResultId() { return resultId; }
    public Learner getLearner() { return learner; }
    public Course getCourse() { return course; }
    public String getQuizName() { return quizName; }
    public double getScore() { return score; }
    public LocalDate getAttemptedOn() { return attemptedOn; }
    public boolean isPassing() { return score >= 60; }
    public String grade() { return isPassing() ? "PASS" : "FAIL"; }
}
