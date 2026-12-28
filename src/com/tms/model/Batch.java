package com.tms.model;

import com.tms.util.Guard;

import java.util.*;

public class Batch {
    private final String batchCode;
    private final Course course;
    private final int capacity;
    private final Map<Integer, Learner> learnersById=new LinkedHashMap<>();

    public Batch(String batchCode, Course course, int capacity) {
        this.batchCode = Guard.requireText(batchCode, "batchCode", Guard.MAX_NAME_LENGTH);
        this.course = Guard.requireNonNull(course, "course must not be null");
        this.capacity = Guard.requiredPositive(capacity, "capacity must not be negative");
    }

    public String getBatchCode() {
        return batchCode;
    }
    public Course getCourse() {
        return course;
    }
    public int getCapacity() {
        return capacity;
    }

    public void addLearner(Learner learner) {
        Objects.requireNonNull(learner, "learner must not be null");
        int id= learner.getLearnerId();
        if(learnersById.containsKey(id)){
            throw new IllegalArgumentException("Learner " + learner.getLearnerId()+ " is already enrolled in batch "+batchCode);
        }
        if(learnersById.size() >=capacity){
            throw new IllegalStateException("Batch " + batchCode + " is full");
        }
        learnersById.put(id, learner);
    }

    public List<Learner> roster() {
        return List.copyOf(learnersById.values());
    }
}
