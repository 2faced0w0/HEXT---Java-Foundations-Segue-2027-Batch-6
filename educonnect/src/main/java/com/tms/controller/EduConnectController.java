package com.tms.controller;

import com.tms.dao.EntityTable;
import com.tms.dao.IEduConnectRepository;
import com.tms.model.Course;
import com.tms.model.CourseLevel;
import com.tms.model.Enrollment;
import com.tms.model.Learner;
import com.tms.model.PaymentStatus;
import com.tms.model.QuizResult;
import com.tms.model.Trainer;
import com.tms.report.EduAnalytics;
import com.tms.service.EduConnectService;
import com.tms.view.ConsoleView;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public final class EduConnectController {
    private final IEduConnectRepository repository;
    private final EduConnectService service;
    private final ConsoleView view;
    private final GlobalExceptionHandler errors;

    public EduConnectController(IEduConnectRepository repository, EduConnectService service,
                                ConsoleView view, GlobalExceptionHandler errors) {
        this.repository = Objects.requireNonNull(repository);
        this.service = Objects.requireNonNull(service);
        this.view = Objects.requireNonNull(view);
        this.errors = Objects.requireNonNull(errors);
    }

    public void run() {
        while (true) {
            try {
                view.menu();
                String choice = view.ask("Choice");
                if (choice.equals("0")) return;
                dispatch(choice);
            } catch (RuntimeException failure) {
                if (!errors.handle(failure, view)) return;
            }
        }
    }

    private void dispatch(String choice) {
        switch (choice) {
            case "1" -> repository.findAll(view.table()).forEach(view::show);
            case "2" -> view.show(repository.find(view.table(), view.number("ID"))
                    .map(Object::toString).orElse("not found"));
            case "3" -> view.show("new ID " + repository.create(view.table(), view.values()));
            case "4" -> view.show("updated " + repository.update(view.table(),
                    view.number("ID"), view.values()));
            case "5" -> view.show("deleted " + repository.delete(view.table(), view.number("ID")));
            case "6" -> view.show("enrollment ID " + service.enroll(
                    view.number("StudentID"), view.number("BatchID")));
            case "7" -> { service.confirmPayment(view.number("EnrollmentID")); view.show("payment confirmed"); }
            case "8" -> { service.grantAccess(view.number("EnrollmentID")); view.show("access granted"); }
            case "9" -> view.show("lesson ID " + service.addLesson(view.number("CourseID"),
                    view.ask("Title"), view.number("SequenceOrder"), view.number("DurationMinutes")));
            case "10" -> view.show("progress " + service.completeLesson(view.number("EnrollmentID"),
                    view.number("LessonID"), LocalDate.parse(view.ask("CompletedOn yyyy-MM-dd"))));
            case "11" -> view.show("result ID " + service.recordQuiz(view.number("StudentID"),
                    view.number("CourseID"), view.ask("QuizName"), view.decimal("Score"),
                    LocalDate.parse(view.ask("AttemptedOn yyyy-MM-dd"))));
            case "12" -> view.show(service.certificate(view.number("EnrollmentID")));
            case "13" -> analytics();
            case "14" -> dashboard();
            default -> view.error("unknown choice");
        }
    }

    private Trainer trainer(int id) {
        Map<String, Object> row = repository.find(EntityTable.INSTRUCTORS, id).orElseThrow();
        Number rating = (Number) row.get("Rating");
        return new Trainer(id, (String) row.get("FirstName"), (String) row.get("LastName"),
                (String) row.get("Email"), (String) row.get("ExpertiseArea"),
                rating == null ? 0 : rating.doubleValue());
    }

    private Course course(int id) {
        Map<String, Object> row = repository.find(EntityTable.COURSES, id).orElseThrow();
        return new Course(id, (String) row.get("Title"),
                trainer(((Number) row.get("InstructorID")).intValue()),
                (BigDecimal) row.get("Price"), CourseLevel.fromText((String) row.get("Level")));
    }

    private List<Enrollment> enrollments() {
        return repository.findAll(EntityTable.ENROLLMENTS).stream().map(row -> {
            int studentId = ((Number) row.get("StudentID")).intValue();
            int courseId = ((Number) row.get("CourseID")).intValue();
            Learner learner = repository.findLearnerById(studentId).orElseThrow();
            return new Enrollment(((Number) row.get("EnrollmentID")).intValue(), learner,
                    course(courseId), ((Date) row.get("EnrolledOn")).toLocalDate(),
                    ((Number) row.get("ProgressPercent")).doubleValue(),
                    PaymentStatus.valueOf((String) row.get("PaymentStatus")));
        }).toList();
    }

    private List<QuizResult> quizzes() {
        return repository.findAll(EntityTable.QUIZ_RESULTS).stream().map(row -> {
            int studentId = ((Number) row.get("StudentID")).intValue();
            int courseId = ((Number) row.get("CourseID")).intValue();
            return new QuizResult(((Number) row.get("ResultID")).intValue(),
                    repository.findLearnerById(studentId).orElseThrow(), course(courseId),
                    (String) row.get("QuizName"), ((Number) row.get("Score")).doubleValue(),
                    ((Date) row.get("AttemptedOn")).toLocalDate());
        }).toList();
    }

    private void analytics() {
        List<Enrollment> enrollmentList = enrollments();
        List<QuizResult> quizList = quizzes();
        List<Trainer> trainers = repository.findAll(EntityTable.INSTRUCTORS).stream()
                .map(row -> trainer(((Number) row.get("InstructorID")).intValue())).toList();
        view.show("top trainers: " + EduAnalytics.getTopRatedTrainers(trainers, 5)
                .stream().map(Trainer::getFullName).toList());
        view.show("at risk below 50: " + EduAnalytics.getAtRiskLearners(enrollmentList, 50)
                .stream().map(e -> e.getLearner().getLearnerId()).toList());
        view.show("average score: " + EduAnalytics.getAverageScoreByCourse(quizList));
        view.show("monthly enrollment: " + EduAnalytics.getMonthlyEnrollmentTrend(enrollmentList));
        view.show("popular courses: " + EduAnalytics.getMostPopularCourses(enrollmentList, 5));
        view.show("completion rate: " + EduAnalytics.getCompletionRateByTrainer(enrollmentList));
    }

    private void dashboard() {
        long start = System.nanoTime();
        int students = repository.findAll(EntityTable.STUDENTS).size();
        int courses = repository.findAll(EntityTable.COURSES).size();
        long sequential = System.nanoTime() - start;
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            start = System.nanoTime();
            Future<Integer> studentTask = executor.submit(() -> repository.findAll(EntityTable.STUDENTS).size());
            Future<Integer> courseTask = executor.submit(() -> repository.findAll(EntityTable.COURSES).size());
            int parallelStudents = studentTask.get();
            int parallelCourses = courseTask.get();
            long parallel = System.nanoTime() - start;
            view.show("students=" + students + "/" + parallelStudents
                    + ", courses=" + courses + "/" + parallelCourses);
            view.show("sequential ns=" + sequential + ", concurrent ns=" + parallel);
        } catch (InterruptedException cause) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("dashboard interrupted", cause);
        } catch (ExecutionException cause) {
            throw new IllegalStateException("dashboard failed", cause.getCause());
        }
    }
}
