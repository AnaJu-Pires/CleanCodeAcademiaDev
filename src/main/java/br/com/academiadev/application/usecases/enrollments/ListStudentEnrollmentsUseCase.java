package br.com.academiadev.application.usecases.enrollments;

import br.com.academiadev.application.repositories.StudentRepository;
import br.com.academiadev.domain.entities.Enrollment;
import br.com.academiadev.domain.entities.Student;
import br.com.academiadev.domain.exceptions.BusinessException;

import java.util.List;

public class ListStudentEnrollmentsUseCase {

    private final StudentRepository studentRepository;

    public ListStudentEnrollmentsUseCase(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public List<Enrollment> execute(String email) {
        Student student = studentRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException("Student not found with email: " + email));

        return student.getEnrollments();
    }
}