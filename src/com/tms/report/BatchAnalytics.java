package com.tms.report;

import com.tms.model.Batch;
import com.tms.model.Learner;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

public final class BatchAnalytics {
    private BatchAnalytics() {
    }

    public static int totalSeatsFilled(List<Batch> batches) {
        Objects.requireNonNull(batches, "batches must not be null");
        return batches.stream().mapToInt(b -> b.roster().size()).sum();
    }

    public static Map<String, Integer> learnersPerCourse(List<Batch> batches) {
        Objects.requireNonNull(batches, "batches must not be null");
        return batches.stream().collect(Collectors.groupingBy(
                b -> b.getCourse().getTitle(), TreeMap::new, Collectors.summingInt(b -> b.roster().size())));
    }

    public static Map<Boolean, List<String>> fullVersusOpen(List<Batch> batches) {
        Objects.requireNonNull(batches, "batches must not be null");
        return batches.stream().collect(Collectors.partitioningBy(
                Batch::isFull, Collectors.mapping(Batch::getBatchCode, Collectors.toList())));
    }

    public static List<String> distinctLearnerNames(List<Batch> batches) {
        Objects.requireNonNull(batches, "batches must not be null");
        return batches.stream()
                .flatMap(b -> b.roster().stream())
                .map(Learner::getFullName)
                .distinct()
                .sorted()
                .toList();
    }

    public static Optional<Batch> emptiestBatch(List<Batch> batches) {
        Objects.requireNonNull(batches, "batches must not be null");
        return batches.stream().min(Comparator.comparingInt(b -> b.roster().size()));
    }

    public static String seatSummary(List<Batch> batches) {
        Objects.requireNonNull(batches, "batches must not be null");
        return batches.stream()
                .map(b -> b.getBatchCode() + " " + b.roster().size() + "/" + b.getCapacity())
                .collect(Collectors.joining(", ", "[", "]"));
    }
}
