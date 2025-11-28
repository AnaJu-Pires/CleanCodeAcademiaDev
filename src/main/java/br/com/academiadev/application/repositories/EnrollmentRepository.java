package br.com.academiadev.application.repositories;

import java.util.Optional;

import br.com.academiadev.domain.entities.Enrollment;

public interface EnrollmentRepository {
    Enrollment save(Enrollment student);
    Optional<Enrollment> findByEmailandTitle(String email, String title);
    Iterable<Enrollment> findAll();
}
