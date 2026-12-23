package com.tms.model;

import com.tms.util.Guard;

import java.math.BigDecimal;
import java.util.Objects;

public class Course {
    private final int courseId;
    private final String title;
    private final BigDecimal price;
    private final CourseLevel level;

    public Course(int courseId, String title, BigDecimal price, CourseLevel level) {
        this.courseId = Guard.requiredPositive(courseId, "courseId");
        this.title=Guard.requireText(title, "title", Guard.MAX_TITLE_LENGTH);
        this.price=Guard.requireNonNegative(price, "price");
        this.level= Objects.requireNonNull(level, "level must not be null");
    }

    public int getCourseId() {
        return courseId;
    }

    public String getTitle() {
        return title;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public CourseLevel getLevel() {
        return level;
    }
}
