package com.tms.rules;

import com.tms.model.Batch;
import com.tms.model.Learner;

import java.util.Objects;
import java.util.function.Predicate;

public final class EnrollmentRules {
    private EnrollmentRules() {

    }

    public static Predicate<Learner> notYetEnrolled(Batch batch){
        Objects.requireNonNull(batch, "batch must not be null");
        return learner -> batch.findLearnerById(learner.getLearnerId()).isEmpty();
    }

    public static Predicate<Learner> seatAvailable(Batch batch){
        Objects.requireNonNull(batch, "batch must not be null");
        return learner-> !batch.isFull();
    }

    public static Predicate<Learner> canEnrollIn(Batch batch){
        return notYetEnrolled(batch).and(seatAvailable(batch));
    }
}
