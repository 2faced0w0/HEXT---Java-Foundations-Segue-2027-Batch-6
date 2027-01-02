package com.tms.model;

import com.tms.util.Guard;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.ArrayList;
import java.util.List;
import com.tms.exception.LessonSequenceException;

public class Course implements Reportable {
    private final int courseId;
    private final String title;
    private final Trainer trainer;
    private final BigDecimal price;
    private final CourseLevel level;
    private final List<Lesson> lessons = new ArrayList<>();

    public Course(int courseId, String title, Trainer trainer, BigDecimal price, CourseLevel level) {
        this.courseId = Guard.requiredPositive(courseId, "courseId");
        this.title=Guard.requireText(title, "title", Guard.MAX_TITLE_LENGTH);
        this.trainer=Objects.requireNonNull(trainer, "trainer must not be null");
        this.price=Guard.requireNonNegative(price, "price");
        this.level= Objects.requireNonNull(level, "level must not be null");
    }

    public int getCourseId() { return courseId; }

    public String getTitle() {
        return title;
    }

    public Trainer getTrainer() { return  trainer; }

    public BigDecimal getPrice() {
        return price;
    }

    public CourseLevel getLevel() {
        return level;
    }
    public List<Lesson> getLessons() { return List.copyOf(lessons); }
    public boolean isPublished() { return !lessons.isEmpty(); }
    public void addLesson(Lesson lesson) {
        Objects.requireNonNull(lesson, "lesson");
        if (lesson.getCourse().getCourseId() != courseId) {
            throw new IllegalArgumentException("lesson belongs to another course");
        }
        if (lessons.stream().anyMatch(l -> l.getSequenceOrder() == lesson.getSequenceOrder())) {
            throw new LessonSequenceException(courseId, lesson.getSequenceOrder());
        }
        lessons.add(lesson);
    }
    public int calculateTotalDuration() {
        return lessons.stream().mapToInt(Lesson::getDurationMinutes).sum();
    }

    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof Course course)) return false;
        return courseId==course.courseId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(courseId);
    }

    @Override
    public String toString() {
        return "Course{id=%d, title='%s'}".formatted(courseId, title);
    }

    @Override
    public String reportLine() {
        return "Course %d | %s | %s | %s".formatted(courseId, title, trainer.getFullName(), price.toPlainString());
    }
}
