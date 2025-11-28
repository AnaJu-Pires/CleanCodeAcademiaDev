package br.com.academiadev.application.usecases.enrollments;

import br.com.academiadev.application.repositories.CourseRepository;
import br.com.academiadev.application.repositories.EnrollmentRepository;
import br.com.academiadev.application.repositories.StudentRepository;
import br.com.academiadev.domain.entities.Course;
import br.com.academiadev.domain.entities.Enrollment;
import br.com.academiadev.domain.entities.Student;
import br.com.academiadev.domain.exceptions.BusinessException;


public class CreateEnrollStudentUseCase {

    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;

    public CreateEnrollStudentUseCase(EnrollmentRepository enrollmentRepository, 
                                      StudentRepository studentRepository, 
                                      CourseRepository courseRepository) {
        this.enrollmentRepository = enrollmentRepository;
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
    }

    public Enrollment execute(String email, String title) {
        Student student = studentRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException("Student not found with email: " + email));

        Course course = courseRepository.findByTitle(title)
                .orElseThrow(() -> new BusinessException("Course not found with title: " + title));

        if (enrollmentRepository.findByEmailandTitle(email, title).isPresent()) {
            throw new BusinessException("Student with email " + email + " is already enrolled in course " + title);
        }

        student.enroll(course);

        Enrollment newEnrollment = student.getEnrollments().stream()
                .filter(e -> e.getCourse().getTitle().equals(title))
                .findFirst()
                .orElseThrow(() -> new BusinessException("Error creating enrollment object."));

        return enrollmentRepository.save(newEnrollment);
    }
}
