package com.tms.app;

import com.tms.model.Course;
import com.tms.model.CourseLevel;

import java.math.BigDecimal;

public class App {
    public static void main(String[] args) {
        Course java = new Course(7, "Java Foundations", new BigDecimal("19999"), CourseLevel.BEGINNER);
        System.out.println(java.getTitle() + " at " + java.getPrice() + "(" + java.getLevel() + ")");
    }
}
