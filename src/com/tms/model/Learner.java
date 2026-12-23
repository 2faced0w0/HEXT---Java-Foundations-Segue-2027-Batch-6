package com.tms.model;

import com.tms.util.Guard;

public class Learner extends Person{

    private final int learnerId;
    public Learner(int learnerId, String firstName, String lastName, String email) {
        super(firstName, lastName, email);
        this.learnerId = Guard.requiredPositive(learnerId, "learnerId");
    }

    public int getLearnerId() {
        return learnerId;
    }

    @Override
    public String role(){
        return "Learner";
    }
}
