package com.tms.exception;

public final class CourseNotFoundException extends TmsException {
    private final int courseId;
    public CourseNotFoundException(int courseId) {
        super("course not found: " + courseId);
        this.courseId = courseId;
    }
    public int getCourseId() { return courseId; }
}
