package com.tms.model;

import com.tms.exception.LessonSequenceException;
import com.tms.util.Guard;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public final class Lesson {
    private final int lessonId;
    private final Course course;
    private final String title;
    private final int sequenceOrder;
    private final int durationMinutes;
    private final Set<Integer> completedLearnerIds = new HashSet<>();

    public Lesson(int lessonId, Course course, String title, int sequenceOrder, int durationMinutes) {
        this.lessonId = Guard.requiredPositive(lessonId, "lessonId");
        this.course = Objects.requireNonNull(course);
        this.title = Guard.requireText(title, "title", Guard.MAX_TITLE_LENGTH);
        this.sequenceOrder = Guard.requiredPositive(sequenceOrder, "sequenceOrder");
        this.durationMinutes = Guard.requiredPositive(durationMinutes, "durationMinutes");
    }

    public int getLessonId() { return lessonId; }
    public Course getCourse() { return course; }
    public String getTitle() { return title; }
    public int getSequenceOrder() { return sequenceOrder; }
    public int getDurationMinutes() { return durationMinutes; }
    public boolean markComplete(Learner learner) {
        return completedLearnerIds.add(Objects.requireNonNull(learner).getLearnerId());
    }
    public boolean isCompleteFor(Learner learner) {
        return completedLearnerIds.contains(Objects.requireNonNull(learner).getLearnerId());
    }
}
