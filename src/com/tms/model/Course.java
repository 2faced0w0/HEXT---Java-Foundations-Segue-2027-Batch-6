package com.tms.model;

import com.tms.util.Guard;

import java.math.BigDecimal;
import java.util.Objects;

public class Course implements Reportable {
    private final int courseId;
    private final String title;
    private final Trainer trainer;
    private final BigDecimal price;
    private final CourseLevel level;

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

    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof Course course)) return false;
        return courseId==course.courseId && title.equals(course.title);
    }

    @Override
    public int hashCode() {
        return Objects.hash(courseId, title);
    }

    @Override
    public String toString() {
        return "Course{id=%id, title='%s'}".formatted(courseId, title);
    }

    @Override
    public String reportLine() {
        return "Course %d | %s | %s | %s".formatted(courseId, title, trainer.getFullName(), price.toPlainString());
    }
}
