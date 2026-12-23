package com.tms.model;

import java.util.Arrays;

public enum CourseLevel {
    BEGINNER,
    INTERMEDIATE,
    ADVANCED;

    public static CourseLevel fromText(String text) {
        if(text==null || text.isBlank()){
            throw new IllegalArgumentException("Level must not be null or blank");
        }
        String wanted=text.strip().toUpperCase();
        for(CourseLevel level : values()){
            if(level.name().equals(wanted)){
                return level;
            }
        }
        throw new IllegalArgumentException("Unknown level "+text+" expected one of "+ Arrays.toString(values()));
    }
}
