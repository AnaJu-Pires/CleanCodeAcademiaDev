package br.com.academiadev.application.usecases.enrollments;

import br.com.academiadev.application.repositories.EnrollmentRepository;
import br.com.academiadev.domain.entities.Enrollment;
import br.com.academiadev.domain.exceptions.BusinessException;

public class UpdateEnrollProgressUseCase {

    private final EnrollmentRepository enrollmentRepository;

    public UpdateEnrollProgressUseCase(EnrollmentRepository enrollmentRepository) {
        this.enrollmentRepository = enrollmentRepository;
    }

    public Enrollment execute(String email, String courseTitle, int hoursToAdd) {
        Enrollment enrollment = enrollmentRepository.findByEmailandTitle(email, courseTitle)
                .orElseThrow(() -> new BusinessException("Enrollment not found for student " + email + " in course " + courseTitle));

        enrollment.addWatchedHours(hoursToAdd);

        return enrollmentRepository.save(enrollment);
    }
}