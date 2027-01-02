package com.tms.report;

import com.tms.model.Course;
import com.tms.model.Enrollment;
import com.tms.model.QuizResult;
import com.tms.model.Trainer;

import java.time.YearMonth;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class EduAnalytics {
    private EduAnalytics() { }

    public record CourseCount(int courseId, long enrollments) { }

    public static List<Trainer> getTopRatedTrainers(List<Trainer> trainers, int topN) {
        Objects.requireNonNull(trainers, "trainers");
        if (topN < 0) throw new IllegalArgumentException("topN must be nonnegative");
        return trainers.stream()
                .sorted(Comparator.comparingDouble(Trainer::getAverageRating).reversed()
                        .thenComparingInt(Trainer::getTrainerId))
                .limit(topN).toList();
    }

    public static List<Enrollment> getAtRiskLearners(List<Enrollment> enrollments,
                                                       double thresholdPercent) {
        Objects.requireNonNull(enrollments, "enrollments");
        if (!(thresholdPercent >= 0 && thresholdPercent <= 100))
            throw new IllegalArgumentException("threshold outside 0..100");
        return enrollments.stream()
                .filter(e -> e.getProgressPercent() < thresholdPercent)
                .toList();
    }

    public static Map<Integer, Double> getAverageScoreByCourse(List<QuizResult> results) {
        Objects.requireNonNull(results, "results");
        return results.stream().collect(Collectors.groupingBy(
                r -> r.getCourse().getCourseId(), TreeMap::new,
                Collectors.averagingDouble(QuizResult::getScore)));
    }

    public static Map<YearMonth, Long> getMonthlyEnrollmentTrend(List<Enrollment> enrollments) {
        Objects.requireNonNull(enrollments, "enrollments");
        return enrollments.stream().collect(Collectors.groupingBy(
                e -> YearMonth.from(e.getEnrolledOn()), TreeMap::new,
                Collectors.counting()));
    }

    public static List<CourseCount> getMostPopularCourses(List<Enrollment> enrollments, int topN) {
        Objects.requireNonNull(enrollments, "enrollments");
        if (topN < 0) throw new IllegalArgumentException("topN must be nonnegative");
        Map<Integer, Long> counts = enrollments.stream().collect(Collectors.groupingBy(
                e -> e.getCourse().getCourseId(), Collectors.counting()));
        return counts.entrySet().stream()
                .map(e -> new CourseCount(e.getKey(), e.getValue()))
                .sorted(Comparator.comparingLong(CourseCount::enrollments).reversed()
                        .thenComparingInt(CourseCount::courseId))
                .limit(topN).toList();
    }

    public static Map<Integer, Double> getCompletionRateByTrainer(List<Enrollment> enrollments) {
        Objects.requireNonNull(enrollments, "enrollments");
        Map<Integer, List<Enrollment>> groups = enrollments.stream().collect(Collectors.groupingBy(
                e -> e.getCourse().getTrainer().getTrainerId(), TreeMap::new, Collectors.toList()));
        Map<Integer, Double> result = new LinkedHashMap<>();
        groups.forEach((trainerId, group) -> result.put(trainerId,
                100.0 * group.stream().filter(Enrollment::isComplete).count() / group.size()));
        return result;
    }
}
