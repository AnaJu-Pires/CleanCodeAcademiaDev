package br.com.academiadev.domain.entities;

import br.com.academiadev.domain.enums.DifficultyLevel;
import br.com.academiadev.domain.enums.SubscriptionPlan;
import br.com.academiadev.domain.exceptions.BusinessException;
import br.com.academiadev.domain.exceptions.EnrollmentException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EnrollmentTest {

    @Test
    void shouldCreateEnrollmentSuccessfully() {
        Student student = new Student("John", "john@email.com", SubscriptionPlan.BASIC);
        Course course = new Course("Java", "Description", "Instructor", 10, DifficultyLevel.BEGINNER);

        Enrollment enrollment = new Enrollment(student, course);

        assertNotNull(enrollment);
        assertEquals(student, enrollment.getStudent());
        assertEquals(course, enrollment.getCourse());
        assertEquals(0, enrollment.getWatchedHours());
        assertNotNull(enrollment.getEnrollmentDate());
    }

    @Test
    void shouldThrowExceptionWhenCreatingWithNulls() {
        Student student = new Student("John", "john@email.com", SubscriptionPlan.BASIC);
        Course course = new Course("Java", "Description", "Instructor", 10, DifficultyLevel.BEGINNER);

        assertThrows(BusinessException.class, () -> new Enrollment(null, course));
        assertThrows(BusinessException.class, () -> new Enrollment(student, null));
    }

    @Test
    void shouldAddWatchedHoursSuccessfully() {
        Student student = new Student("John", "john@email.com", SubscriptionPlan.BASIC);
        Course course = new Course("Java", "Description", "Instructor", 10, DifficultyLevel.BEGINNER);
        Enrollment enrollment = new Enrollment(student, course);

        enrollment.addWatchedHours(5);

        assertEquals(5, enrollment.getWatchedHours());
        assertEquals(50, enrollment.getProgressPercentage());
        assertFalse(enrollment.isCompleted());
    }

    @Test
    void shouldThrowExceptionWhenAddingNegativeHours() {
        Student student = new Student("John", "john@email.com", SubscriptionPlan.BASIC);
        Course course = new Course("Java", "Description", "Instructor", 10, DifficultyLevel.BEGINNER);
        Enrollment enrollment = new Enrollment(student, course);

        assertThrows(EnrollmentException.class, () -> enrollment.addWatchedHours(-1));
    }

    @Test
    void shouldThrowExceptionWhenHoursExceedDuration() {
        Student student = new Student("John", "john@email.com", SubscriptionPlan.BASIC);
        Course course = new Course("Java", "Description", "Instructor", 10, DifficultyLevel.BEGINNER);
        Enrollment enrollment = new Enrollment(student, course);


        assertThrows(EnrollmentException.class, () -> enrollment.addWatchedHours(11));
    }

    @Test
    void shouldCompleteCourse() {
        Student student = new Student("John", "john@email.com", SubscriptionPlan.BASIC);
        Course course = new Course("Java", "Description", "Instructor", 10, DifficultyLevel.BEGINNER);
        Enrollment enrollment = new Enrollment(student, course);

        enrollment.addWatchedHours(10);

        assertEquals(10, enrollment.getWatchedHours());
        assertEquals(100, enrollment.getProgressPercentage());
        assertTrue(enrollment.isCompleted());
    }

    @Test
    void shouldReturnCorrectToStringForCsv() {
        Student student = new Student("John", "john@email.com", SubscriptionPlan.BASIC);
        Course course = new Course("Java Basics", "Description", "Instructor", 20, DifficultyLevel.BEGINNER);
        Enrollment enrollment = new Enrollment(student, course);

        assertEquals("Java Basics (0%)", enrollment.toString());

        enrollment.addWatchedHours(10);
        assertEquals("Java Basics (50%)", enrollment.toString());


        enrollment.addWatchedHours(10);
        assertEquals("Java Basics (100%)", enrollment.toString());
    }
    

}