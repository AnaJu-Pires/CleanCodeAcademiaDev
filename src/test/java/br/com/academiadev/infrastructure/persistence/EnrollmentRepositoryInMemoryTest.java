package br.com.academiadev.infrastructure.persistence;

import br.com.academiadev.domain.entities.Course;
import br.com.academiadev.domain.entities.Enrollment;
import br.com.academiadev.domain.entities.Student;
import br.com.academiadev.domain.enums.DifficultyLevel;
import br.com.academiadev.domain.enums.SubscriptionPlan;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class EnrollmentRepositoryInMemoryTest {

    @Test
    void shouldSaveAndFindEnrollmentByEmailAndTitle() {
        EnrollmentRepositoryInMemory repository = new EnrollmentRepositoryInMemory();
        Student student = new Student("Lucas", "lucas@email.com", SubscriptionPlan.BASIC);
        Course course = new Course("Java Basics", "Learn Java", "Instructor", 10, DifficultyLevel.BEGINNER);
        
        Enrollment enrollment = new Enrollment(student, course);

        repository.save(enrollment);
        
        Optional<Enrollment> found = repository.findByEmailandTitle("lucas@email.com", "Java Basics");

        assertTrue(found.isPresent());
        assertEquals("lucas@email.com", found.get().getStudent().getEmail());
        assertEquals("Java Basics", found.get().getCourse().getTitle());
    }

    @Test
    void shouldReturnEmptyWhenEnrollmentDoesNotExist() {
        EnrollmentRepositoryInMemory repository = new EnrollmentRepositoryInMemory();
        Optional<Enrollment> found = repository.findByEmailandTitle("naoexiste@email.com", "Curso Fantasma");
        assertTrue(found.isEmpty());
    }

    @Test
    void shouldReturnAllEnrollments() {
        EnrollmentRepositoryInMemory repository = new EnrollmentRepositoryInMemory();

        Student student1 = new Student("Lucas", "lucas@email.com", SubscriptionPlan.BASIC);
        Student student2 = new Student("Maria", "maria@email.com", SubscriptionPlan.PREMIUM);
        Course course = new Course("Java Basics", "Learn Java", "Instructor", 10, DifficultyLevel.BEGINNER);

        Enrollment enrollment1 = new Enrollment(student1, course);
        Enrollment enrollment2 = new Enrollment(student2, course);

        repository.save(enrollment1);
        repository.save(enrollment2);

        Iterable<Enrollment> all = repository.findAll();
        List<Enrollment> list = new ArrayList<>();
        all.forEach(list::add);

        assertEquals(2, list.size());
    }
}