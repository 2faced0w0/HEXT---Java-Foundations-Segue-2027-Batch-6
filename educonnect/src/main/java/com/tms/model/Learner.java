package com.tms.model;

import com.tms.util.Guard;
import com.tms.exception.TmsException;
import java.util.Objects;

public class Learner extends Person implements Reportable {

    private final int learnerId;
    public Learner(int learnerId, String firstName, String lastName, String email) {
        super(firstName, lastName, email);
        this.learnerId = Guard.requiredPositive(learnerId, "learnerId");
    }

    public int getLearnerId() {
        return learnerId;
    }

    public static Learner fromCsv(String line) {
        Objects.requireNonNull(line, "line must not be null");
        String[] parts = line.split(",");
        if (parts.length != 4) {
            throw new TmsException("expected 4 fields but found " + parts.length + " in: " + line);
        }
        int id;
        try {
            id = Integer.parseInt(parts[0].strip());
        } catch (NumberFormatException e) {
            throw new TmsException("learner id is not a number in: " + line, e);
        }
        return new Learner(id, parts[1], parts[2], parts[3]);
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
