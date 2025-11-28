package br.com.academiadev.application.usecases.enrollments;

import br.com.academiadev.application.repositories.StudentRepository;
import br.com.academiadev.domain.entities.Course;
import br.com.academiadev.domain.entities.Enrollment;
import br.com.academiadev.domain.entities.Student;
import br.com.academiadev.domain.enums.DifficultyLevel;
import br.com.academiadev.domain.enums.SubscriptionPlan;
import br.com.academiadev.domain.exceptions.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ListStudentEnrollmentsUseCaseTest {

    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private ListStudentEnrollmentsUseCase useCase;

    @Test
    void shouldReturnEnrollmentsWhenStudentExists() {
        String email = "joao@email.com";
        Student student = new Student("Joao", email, SubscriptionPlan.PREMIUM);
        
        Course course1 = new Course("Java Basics", "Intro to Java", "Instructor A", 10, DifficultyLevel.BEGINNER);
        Course course2 = new Course("Advanced Java", "Deep dive", "Instructor B", 20, DifficultyLevel.ADVANCED);
        
        student.enroll(course1);
        student.enroll(course2);

        when(studentRepository.findByEmail(email)).thenReturn(Optional.of(student));

        List<Enrollment> result = useCase.execute(email);

        assertNotNull(result);
        assertEquals(2, result.size());
        
        assertTrue(result.stream().anyMatch(e -> e.getCourse().getTitle().equals("Java Basics")));
        assertTrue(result.stream().anyMatch(e -> e.getCourse().getTitle().equals("Advanced Java")));
        
        verify(studentRepository, times(1)).findByEmail(email);
    }

    @Test
    void shouldReturnEmptyListWhenStudentHasNoEnrollments() {
        String email = "maria@email.com";
        Student student = new Student("Maria", email, SubscriptionPlan.BASIC);

        when(studentRepository.findByEmail(email)).thenReturn(Optional.of(student));

        List<Enrollment> result = useCase.execute(email);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        
        verify(studentRepository, times(1)).findByEmail(email);
    }

    @Test
    void shouldThrowExceptionWhenStudentNotFound() {
        String email = "naoexiste@email.com";
        when(studentRepository.findByEmail(email)).thenReturn(Optional.empty());

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            useCase.execute(email);
        });

        assertEquals("Student not found with email: " + email, exception.getMessage());
        verify(studentRepository, times(1)).findByEmail(email);
    }
}