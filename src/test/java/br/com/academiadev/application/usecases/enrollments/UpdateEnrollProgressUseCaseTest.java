package br.com.academiadev.application.usecases.enrollments;

import br.com.academiadev.application.repositories.EnrollmentRepository;
import br.com.academiadev.domain.entities.Course;
import br.com.academiadev.domain.entities.Enrollment;
import br.com.academiadev.domain.entities.Student;
import br.com.academiadev.domain.enums.DifficultyLevel;
import br.com.academiadev.domain.enums.SubscriptionPlan;
import br.com.academiadev.domain.exceptions.BusinessException;
import br.com.academiadev.domain.exceptions.EnrollmentException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UpdateEnrollProgressUseCaseTest {

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @InjectMocks
    private UpdateEnrollProgressUseCase useCase;

    @Test
    void shouldUpdateProgressSuccessfully() {
        Student student = new Student("John", "john@email.com", SubscriptionPlan.BASIC);
        Course course = new Course("Java", "Desc", "Inst", 10, DifficultyLevel.BEGINNER);
        Enrollment enrollment = new Enrollment(student, course);

        when(enrollmentRepository.findByEmailandTitle("john@email.com", "Java"))
                .thenReturn(Optional.of(enrollment));
        
        when(enrollmentRepository.save(any(Enrollment.class))).thenAnswer(i -> i.getArgument(0));

        Enrollment result = useCase.execute("john@email.com", "Java", 5);

        assertEquals(5, result.getWatchedHours());
        assertEquals(50, result.getProgressPercentage());
        verify(enrollmentRepository, times(1)).save(enrollment);
    }

    @Test
    void shouldThrowExceptionWhenEnrollmentNotFound() {
        when(enrollmentRepository.findByEmailandTitle("john@email.com", "Java"))
                .thenReturn(Optional.empty());

        assertThrows(BusinessException.class, () -> {
            useCase.execute("john@email.com", "Java", 2);
        });

        verify(enrollmentRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenHoursExceedDuration() {
        Student student = new Student("John", "john@email.com", SubscriptionPlan.BASIC);
        Course course = new Course("Java", "Desc", "Inst", 10, DifficultyLevel.BEGINNER);
        Enrollment enrollment = new Enrollment(student, course);

        when(enrollmentRepository.findByEmailandTitle("john@email.com", "Java"))
                .thenReturn(Optional.of(enrollment));

        assertThrows(EnrollmentException.class, () -> {
            useCase.execute("john@email.com", "Java", 11);
        });

        verify(enrollmentRepository, never()).save(any());
    }
}