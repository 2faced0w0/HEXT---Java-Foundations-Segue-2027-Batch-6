package com.tms.app;

import com.tms.exception.BatchFullException;
import com.tms.exception.DuplicateLearnerException;
import com.tms.exception.LearnerNotFoundException;
import com.tms.exception.TmsException;
import com.tms.model.Batch;
import com.tms.model.Course;
import com.tms.model.CourseLevel;
import com.tms.model.Learner;
import com.tms.model.Trainer;
import com.tms.report.BatchAnalytics;
import com.tms.util.ReportSession;

import java.math.BigDecimal;
import java.util.List;

public class Day16Demo {
    public static void main(String[] args) {
        Trainer trainer = new Trainer(3, "Meera", "Rao", "meera@example.test", "Java");
        Course java = new Course(7, "Java Foundations", trainer,
                new BigDecimal("19999"), CourseLevel.BEGINNER);
        Batch b1 = new Batch("B1", java, 2, null);
        Learner asha = new Learner(11, "Asha", "Sen", "asha@example.test");
        Learner bela = new Learner(12, "Bela", "Iyer", "bela@example.test");
        Learner chitra = new Learner(13, "Chitra", "Nair", "chitra@example.test");
        b1.addLearner(asha);
        b1.addLearner(bela);

        try {
            b1.addLearner(asha);
        } catch (DuplicateLearnerException e) {
            System.out.println("duplicate: learner " + e.getLearnerId() + " already in " + e.getBatchCode());
        }
        try {
            b1.addLearner(chitra);
        } catch (BatchFullException e) {
            System.out.println("full: " + e.getBatchCode() + " holds only " + e.getCapacity());
        }
        System.out.println("learner 11: " + b1.requireLearner(11).getFullName());
        try {
            b1.requireLearner(99);
        } catch (LearnerNotFoundException e) {
            System.out.println("missing: " + e.getMessage());
        }
        try {
            b1.addLearner(chitra);
        } catch (TmsException e) {
            System.out.println("any TMS failure: " + e.getMessage());
        }
        System.out.println("size after failures: " + b1.roster().size());

        System.out.println(Learner.fromCsv("14,Divya,Rao,divya@example.test"));
        try {
            Learner.fromCsv("1x,Divya,Rao,divya@example.test");
        } catch (TmsException e) {
            System.out.println(e.getMessage());
            System.out.println("cause: " + e.getCause());
        }

        try (ReportSession session = new ReportSession("B1 roster")) {
            for (Learner learner : b1.roster()) {
                session.line(learner.reportLine());
            }
            b1.addLearner(chitra);
            session.line("never printed");
        } catch (BatchFullException e) {
            System.out.println("report stopped: " + e.getMessage());
        }

        Course sql = new Course(8, "SQL Essentials", trainer,
                new BigDecimal("14999"), CourseLevel.BEGINNER);
        Batch b2 = new Batch("B2", java, 3, null);
        b2.addLearner(chitra);
        Batch b3 = new Batch("B3", sql, 4, null);
        b3.addLearner(asha);
        b3.addLearner(Learner.fromCsv("14,Divya,Rao,divya@example.test"));
        List<Batch> batches = List.of(b1, b2, b3);
        System.out.println(BatchAnalytics.seatSummary(batches));
        System.out.println("seats filled: " + BatchAnalytics.totalSeatsFilled(batches));
        System.out.println("per course: " + BatchAnalytics.learnersPerCourse(batches));
        System.out.println("full vs open: " + BatchAnalytics.fullVersusOpen(batches));
        System.out.println("learners: " + BatchAnalytics.distinctLearnerNames(batches));
        System.out.println("emptiest: " + BatchAnalytics.emptiestBatch(batches).map(Batch::getBatchCode).orElse("none"));
        System.out.println("emptiest of none: " + BatchAnalytics.emptiestBatch(List.of()).map(Batch::getBatchCode).orElse("none"));
    }
}