package com.tms.app;

import com.tms.model.Course;
import com.tms.model.CourseLevel;
import com.tms.model.Learner;
import com.tms.model.Trainer;
import com.tms.util.ReportFormatter;

import java.math.BigDecimal;
import java.util.HashSet;

public class App {
    public static void main(String[] args) {
        Trainer trainer=new Trainer(
                3,
                "Meera",
                "Rao",
                "meerarao@gmail.com",
                "java"
        );

        Course java=new Course(
                7,
                "Java Foundations",
                trainer,
                new BigDecimal("19999"),
                CourseLevel.BEGINNER
        );

        //System.out.println(java.getTitle() + " taught by " + java.getTrainer().getFullName());

        Learner first=new Learner(
                11,
                "Asha",
                "Sen",
                "ashasen@gmail.com"
        );

        Learner sameId=new Learner(
                11,
                "Asha",
                "Sen",
                "ashasen@gmail.com"
        );

        HashSet<Learner> unique=new HashSet<>();
        unique.add(first);
        unique.add(sameId);
        //System.out.println("same learner " + first.equals(sameId));
        //System.out.println("unique learners " + unique.size());

        //System.out.println(first);

        System.out.println(ReportFormatter.format(java, first));

    }
}
