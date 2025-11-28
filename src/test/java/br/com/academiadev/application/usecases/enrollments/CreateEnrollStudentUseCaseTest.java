package br.com.academiadev.application.usecases.enrollments;

import br.com.academiadev.application.repositories.CourseRepository;
import br.com.academiadev.application.repositories.EnrollmentRepository;
import br.com.academiadev.application.repositories.StudentRepository;
import br.com.academiadev.domain.entities.Course;
import br.com.academiadev.domain.entities.Enrollment;
import br.com.academiadev.domain.entities.Student;
import br.com.academiadev.domain.enums.DifficultyLevel;
import br.com.academiadev.domain.enums.SubscriptionPlan;
import br.com.academiadev.domain.exceptions.BusinessException;
import br.com.academiadev.domain.exceptions.EnrollmentException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateEnrollStudentUseCaseTest {

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private CourseRepository courseRepository;

    @InjectMocks
    private CreateEnrollStudentUseCase useCase;

    private Student student;
    private Course course;

    @BeforeEach
    void setUp() {
        student = new Student("John Doe", "john@email.com", SubscriptionPlan.BASIC);
        course = new Course("Java Masterclass", "Learn Java", "Instructor", 20, DifficultyLevel.INTERMEDIATE);
    }

    @Test
    void shouldEnrollStudentSuccessfully() {
        when(studentRepository.findByEmail("john@email.com")).thenReturn(Optional.of(student));
        when(courseRepository.findByTitle("Java Masterclass")).thenReturn(Optional.of(course));
        when(enrollmentRepository.findByEmailandTitle(anyString(), anyString())).thenReturn(Optional.empty());

        when(enrollmentRepository.save(any(Enrollment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Enrollment result = useCase.execute("john@email.com", "Java Masterclass");

        assertNotNull(result);
        assertEquals(student, result.getStudent());
        assertEquals(course, result.getCourse());
        assertTrue(student.getEnrollments().contains(result));
        
        verify(enrollmentRepository, times(1)).save(any(Enrollment.class));
    }

    @Test
    void shouldThrowExceptionWhenStudentNotFound() {
        when(studentRepository.findByEmail("john@email.com")).thenReturn(Optional.empty());

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            useCase.execute("john@email.com", "Java Masterclass");
        });

        assertEquals("Student not found with email: john@email.com", exception.getMessage());
        verify(enrollmentRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenCourseNotFound() {
        when(studentRepository.findByEmail("john@email.com")).thenReturn(Optional.of(student));
        when(courseRepository.findByTitle("Java Masterclass")).thenReturn(Optional.empty());

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            useCase.execute("john@email.com", "Java Masterclass");
        });

        assertEquals("Course not found with title: Java Masterclass", exception.getMessage());
        verify(enrollmentRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenStudentAlreadyEnrolledInRepository() {
        when(studentRepository.findByEmail("john@email.com")).thenReturn(Optional.of(student));
        when(courseRepository.findByTitle("Java Masterclass")).thenReturn(Optional.of(course));
        
        Enrollment existingEnrollment = new Enrollment(student, course);
        when(enrollmentRepository.findByEmailandTitle("john@email.com", "Java Masterclass"))
                .thenReturn(Optional.of(existingEnrollment));

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            useCase.execute("john@email.com", "Java Masterclass");
        });

        assertTrue(exception.getMessage().contains("is already enrolled"));
        verify(enrollmentRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenPlanLimitReached() {
        int limit = student.getSubscriptionPlan().getMaxActiveCourses();
        for (int i = 0; i < limit; i++) {
            Course c = new Course("Course " + i, "Desc", "Inst", 10, DifficultyLevel.BEGINNER);
            student.enroll(c); 
        }

        when(studentRepository.findByEmail("john@email.com")).thenReturn(Optional.of(student));
        when(courseRepository.findByTitle("Java Masterclass")).thenReturn(Optional.of(course));
        when(enrollmentRepository.findByEmailandTitle(anyString(), anyString())).thenReturn(Optional.empty());

        assertThrows(EnrollmentException.class, () -> {
            useCase.execute("john@email.com", "Java Masterclass");
        });

        verify(enrollmentRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenEnrollmentObjectIsNotFoundAfterEnroll() {
        // Cenario: Mockamos o Student para simular um erro interno onde o enroll nao persiste na lista
        Student mockedStudent = mock(Student.class);
        
        when(studentRepository.findByEmail("john@email.com")).thenReturn(Optional.of(mockedStudent));
        when(courseRepository.findByTitle("Java Masterclass")).thenReturn(Optional.of(course));
        when(enrollmentRepository.findByEmailandTitle(anyString(), anyString())).thenReturn(Optional.empty());

        // Simulamos que o enroll roda sem erro
        doNothing().when(mockedStudent).enroll(course);
        // Mas simulamos que a lista volta vazia (o que causa o erro "Error creating enrollment object")
        when(mockedStudent.getEnrollments()).thenReturn(Collections.emptyList());

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            useCase.execute("john@email.com", "Java Masterclass");
        });

        assertEquals("Error creating enrollment object.", exception.getMessage());
        verify(enrollmentRepository, never()).save(any());
    }
}