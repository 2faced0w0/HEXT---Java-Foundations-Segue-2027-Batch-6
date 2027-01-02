package com.tms.app;

import com.tms.model.*;
import com.tms.util.ReportFormatter;

import java.math.BigDecimal;
import java.time.LocalDate;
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

        BatchSchedule schedule = new BatchSchedule(LocalDate.of(2026, 12, 20), LocalDate.of(2027, 1, 11));
        Batch scheduled=new Batch("B3", java, 3, schedule);
        System.out.print("schedule: "+schedule+" ("+schedule.lengthInDays()+" days)");

        for (LocalDate today: List.of(LocalDate.of(2026, 12, 28), LocalDate.of(2027, 1, 11))) {
            System.out.println(today+" -> "+scheduled.getSchedule()
                    .map(s->s.statusOn(today))
                    .orElse("no schedule"));
        }
        System.out.println("B1 -> "+scheduled.getSchedule()
                .map(s->s.statusOn(LocalDate.of(2026, 12, 28)))
                .orElse("no schedule"));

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

        //Batch batch = new Batch("B1", java, 2);
        Learner first=new Learner(20, "Ayush", "Pandey", "ayushp@tmsapp.com");
        Learner second=new Learner(21, "Bela", "Iyer", "belaiyer@tmsapp.com");
        //Learner third=new Learner(22, "Chetan", "Bhagat", "chetanb@tmsapp.com");
        //batch.addLearner(second);
        //batch.addLearner(first);
        //batch.addLearner(third);
        //System.out.println("joined "+batch.roster());

        //System.out.println("by name: "+batch.rosterSortedByName());
    }
}
