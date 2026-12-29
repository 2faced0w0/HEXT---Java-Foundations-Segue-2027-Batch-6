package com.tms.model;

import com.tms.util.Guard;
import com.tms.exception.BatchFullException;
import com.tms.exception.DuplicateLearnerException;
import com.tms.exception.LearnerNotFoundException;

import java.util.*;

public class Batch {
    private final String code;
    private final Course course;
    private final int capacity;
    private final Map<Integer, Learner> learnersById=new LinkedHashMap<>();
    private final BatchSchedule schedule;

    public Batch(String code, Course course, int capacity, BatchSchedule schedule) {
        this.code = Guard.requireText(code, "batchCode", Guard.MAX_NAME_LENGTH);
        this.course = Guard.requireNonNull(course, "course must not be null");
        this.capacity = Guard.requiredPositive(capacity, "capacity must not be negative");
        this.schedule=schedule;
    }

    public String getBatchCode() {
        return code;
    }
    public Course getCourse() {
        return course;
    }
    public int getCapacity() {
        return capacity;
    }
    public boolean isFull(){
        return learnersById.size()>=capacity;
    }
    public Optional<Learner> findLearnerById(int learnerId) {
        return Optional.ofNullable(learnersById.get(learnerId));
    }
    public Optional<BatchSchedule> getSchedule() {
        return Optional.ofNullable(schedule);
    }

    public Learner requireLearner(int learnerId) {
        return findLearnerById(learnerId)
                .orElseThrow(() -> new LearnerNotFoundException(learnerId));
    }

    public void addLearner(Learner learner) {
        Objects.requireNonNull(learner, "learner must not be null");
        int id = learner.getLearnerId();
        if (learnersById.containsKey(id)) {
            throw new DuplicateLearnerException(code, id);
        }
        if (isFull()) {
            throw new BatchFullException(code, capacity);
        }
        learnersById.put(id, learner);
    }

    public List<Learner> roster() {
        return List.copyOf(learnersById.values());
    }

    public List<Learner> rosterSortedByName() {
        List<Learner> learners=new ArrayList<>(learnersById.values());
        learners.sort(Comparator.comparing(Learner::getLastName, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(Learner::getFirstName, String.CASE_INSENSITIVE_ORDER)
                .thenComparingInt(Learner::getLearnerId));

        /**
        Collections.sort(learners, (left, right)->{
            int byLast=left.getLastName().compareToIgnoreCase(right.getLastName());
            if(byLast!=0) return byLast;
            int byFirst=left.getFirstName().compareToIgnoreCase(right.getFirstName());
            if(byFirst!=0) return byFirst;
            return Integer.compare(left.getLearnerId(), right.getLearnerId());
                }
                */

                /**
                 * new Comparator<Learner>() {
            @Override
            public int compare(Learner left, Learner right) {
                int byLast=left.getLastName().compareToIgnoreCase(right.getLastName());
                if(byLast!=0) return byLast;
                int byFirst= left.getFirstName().compareToIgnoreCase(right.getFirstName());
                if(byFirst!=0) return byFirst;
                return Integer.compare(left.getLearnerId(), right.getLearnerId());
            }
                 */

        return List.copyOf(learners);
    }
}
