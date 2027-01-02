package com.tms.app;

import com.tms.model.Batch;
import com.tms.model.Course;
import com.tms.model.CourseLevel;
import com.tms.model.Learner;
import com.tms.model.Trainer;
import com.tms.report.BatchAnalytics;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class Day17ThreadsDemo {
    public static void main(String[] args) {
        Trainer trainer = new Trainer(3, "Meera", "Rao", "meera@example.test", "Java");
        Course course = new Course(7, "Java Foundations", trainer,
                new BigDecimal("19999"), CourseLevel.BEGINNER);
        Batch batch = new Batch("B1", course, 2, null);
        batch.addLearner(new Learner(11, "Asha", "Sen", "asha@example.test"));
        batch.addLearner(new Learner(12, "Bela", "Iyer", "bela@example.test"));
        List<Batch> snapshot = List.of(batch);

        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            Future<String> seats = executor.submit(() -> BatchAnalytics.seatSummary(snapshot));
            Future<Integer> count = executor.submit(() -> BatchAnalytics.totalSeatsFilled(snapshot));
            System.out.println(seats.get());
            System.out.println("seats filled: " + count.get());
        } catch (InterruptedException cause) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("report wait interrupted", cause);
        } catch (ExecutionException cause) {
            throw new IllegalStateException("report task failed", cause.getCause());
        }
    }
}
