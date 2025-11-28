package br.com.academiadev.infrastructure.persistence;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import br.com.academiadev.application.repositories.EnrollmentRepository;

import br.com.academiadev.domain.entities.Enrollment;


public class EnrollmentRepositoryInMemory implements EnrollmentRepository {

    private final Map<String, Enrollment> database = new HashMap<>();
    @Override
    public Enrollment save(Enrollment enrollment) {
        database.put(enrollment.getStudent().getEmail(), enrollment);
        return enrollment;
    }

    @Override
    public Optional<Enrollment> findByEmailandTitle(String email, String title) {
        return database.values().stream() 
                .filter(e -> e.getStudent().getEmail().equalsIgnoreCase(email))
                .filter(e -> e.getCourse().getTitle().equalsIgnoreCase(title))
                .findFirst(); 
    }

    @Override
    public Iterable<Enrollment> findAll() {
        return new ArrayList<>(database.values());
    }
}
