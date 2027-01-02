package com.tms.model;

import com.tms.util.Guard;
import java.util.ArrayList;
import java.util.List;

/**
 InstructorID, FirstName, LastName, ExpertiseArea, Rating
 */

public class Trainer extends Person{
    private final int trainerId;
    private final String expertiseArea;
    private final double rating;
    private final List<Course> courses = new ArrayList<>();

    public Trainer(int trainerId, String firstName, String lastName, String email, String expertiseArea) {
        this(trainerId, firstName, lastName, email, expertiseArea, 0);
    }

    public Trainer(int trainerId, String firstName, String lastName, String email,
                   String expertiseArea, double rating) {
        super(firstName, lastName, email);
        this.trainerId = Guard.requiredPositive(trainerId, "trainerId");
        this.expertiseArea = Guard.requireText(expertiseArea,"expertiseArea", Guard.MAX_NAME_LENGTH);
        this.rating = Guard.requireRange(rating, 0, 5, "rating");
    }

    public int getTrainerId() {
        return trainerId;
    }
    public String getExpertiseArea() {
        return expertiseArea;
    }
    public double getAverageRating() { return rating; }
    public List<Course> getCourses() { return List.copyOf(courses); }
    public void createCourse(Course course) {
        if (course == null || course.getTrainer().getTrainerId() != trainerId) {
            throw new IllegalArgumentException("course belongs to another trainer");
        }
        if (courses.stream().anyMatch(c -> c.getCourseId() == course.getCourseId())) {
            throw new IllegalArgumentException("course already listed");
        }
        courses.add(course);
    }
    public boolean isPubliclyListed() { return courses.stream().anyMatch(Course::isPublished); }

    @Override
    public String role(){
        return "Trainer";
    }
}
