package com.tms.model;

import com.tms.util.Guard;

public class Learner extends Person implements Reportable {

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

    @Override
    public boolean equals(Object other) {
        if(this==other)
            return true;
        if(!(other instanceof Learner l1))
            return false;
        return learnerId==l1.learnerId;
    }

    @Override
    public int hashCode(){
        return Integer.hashCode(learnerId);
    }

    @Override
    public String toString(){
        return "Learner{id=%d, name='%s'}".formatted(learnerId, getFullName());
    }

    @Override
    public String reportLine(){
        return "Learner %d | %s".formatted(learnerId, getFullName());
    }

}
