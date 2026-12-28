package com.tms.app;

import com.tms.model.Course;
import com.tms.model.CourseLevel;
import com.tms.model.Learner;
import com.tms.model.Trainer;
import com.tms.util.ReportFormatter;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class App {
    public static void main(String[] args) {
        Trainer trainer = new Trainer(
                3,
                "Meera",
                "Rao",
                "meerarao@gmail.com",
                "java"
        );

        Course java = new Course(
                7,
                "Java Foundations",
                trainer,
                new BigDecimal("19999"),
                CourseLevel.BEGINNER
        );

        List<Learner> incoming = List.of(
                new Learner(11, "Asha", "Sen", "asha@tms.com"),
                new Learner(12, "Rahul", "Sharma", "rahul@tms.com"),
                new Learner(13, "Priya", "Nair", "priya@tms.com"),
                new Learner(14, "Arjun", "Reddy", "arjun@tms.com"),
                new Learner(15, "Sneha", "Iyer", "sneha@tms.com"),
                new Learner(13, "Priya", "Nair", "priya@tms.com"),
                new Learner(11, "Asha", "Sen", "asha@tms.com")
        );

        Set<Learner> unique=new LinkedHashSet<>(incoming);
        System.out.println("received "+incoming.size() +", unique "+unique.size());

        Course renamed=new Course(7,
                "Java Basics",
                trainer,
                new BigDecimal("19999"),
                CourseLevel.BEGINNER
        );
        System.out.println("same course: " + java.equals(renamed));
        System.out.println(java.toString());
    }
}
