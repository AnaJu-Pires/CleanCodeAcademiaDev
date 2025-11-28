package br.com.academiadev.application.usecases.reports;

import br.com.academiadev.application.usecases.courses.ListCoursesUseCase;
import br.com.academiadev.application.usecases.students.ListStudentsUseCase;
import br.com.academiadev.domain.entities.Course;
import br.com.academiadev.domain.entities.Enrollment;
import br.com.academiadev.domain.entities.Student;
import br.com.academiadev.domain.enums.DifficultyLevel;
import br.com.academiadev.domain.enums.SubscriptionPlan;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class GenerateReportsUseCase {

    private final ListStudentsUseCase listStudentsUseCase;
    private final ListCoursesUseCase listCoursesUseCase;

    public GenerateReportsUseCase(ListStudentsUseCase listStudentsUseCase, ListCoursesUseCase listCoursesUseCase) {
        this.listStudentsUseCase = listStudentsUseCase;
        this.listCoursesUseCase = listCoursesUseCase;
    }


    public List<String> getStudentEmails() {
        List<Student> students = toList(listStudentsUseCase.execute());
        
        return students.stream()
                .map(Student::getEmail) 
                .collect(Collectors.toList());
    }

    public List<Student> getPremiumStudents() {
        List<Student> students = toList(listStudentsUseCase.execute());
        return students.stream()
                .filter(s -> s.getSubscriptionPlan() == SubscriptionPlan.PREMIUM)
                .collect(Collectors.toList());
    }

    public int getTotalCourseHours() {
        List<Course> courses = toList(listCoursesUseCase.execute());
        return courses.stream()
                .map(Course::getDurationHours)
                .reduce(0, Integer::sum);
    }

    public List<Course> getCoursesByDifficulty(DifficultyLevel level) {
        return toList(listCoursesUseCase.execute()).stream()
                .filter(c -> c.getDifficultyLevel() == level)
                .collect(Collectors.toList());
    }

    public List<String> getUniqueInstructors() {
        return toList(listCoursesUseCase.execute()).stream()
                .map(Course::getInstructorName)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }


    public Map<SubscriptionPlan, List<Student>> groupStudentsByPlan() {
        return toList(listStudentsUseCase.execute()).stream()
                .collect(Collectors.groupingBy(Student::getSubscriptionPlan));
    }


    public double calculateOverallProgress() {
        List<Student> students = toList(listStudentsUseCase.execute());
        return students.stream()
                .flatMap(s -> s.getEnrollments().stream())
                .mapToInt(Enrollment::getProgressPercentage)
                .average()
                .orElse(0.0);
    }

    public Student getMostEngagedStudent() {
        List<Student> students = toList(listStudentsUseCase.execute());
        return students.stream()
                .max(Comparator.comparingInt(student -> 
                    student.getEnrollments().stream()
                           .mapToInt(Enrollment::getWatchedHours)
                           .sum()
                ))
                .orElse(null);
    }


    public List<Course> getAllCourses() {
        return toList(listCoursesUseCase.execute());
    }

    public List<Student> getAllStudents() {
        return toList(listStudentsUseCase.execute());
    }

    private <T> List<T> toList(Iterable<T> iterable) {
        List<T> list = new ArrayList<>();
        iterable.forEach(list::add);
        return list;
    }
}