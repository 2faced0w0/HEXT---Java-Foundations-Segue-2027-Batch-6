package com.tms.exception;

public final class LessonSequenceException extends TmsException {
    private final int courseId;
    private final int order;
    public LessonSequenceException(int courseId, int order) {
        super("lesson sequence " + order + " already exists in course " + courseId);
        this.courseId = courseId;
        this.order = order;
    }
    public LessonSequenceException(int courseId, int order, Throwable cause) {
        super("lesson sequence " + order + " already exists in course " + courseId, cause);
        this.courseId = courseId;
        this.order = order;
    }
    public int getCourseId() { return courseId; }
    public int getOrder() { return order; }
}
