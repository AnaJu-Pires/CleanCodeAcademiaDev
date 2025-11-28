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
        String compositeKey = enrollment.getStudent().getEmail() + "-" + enrollment.getCourse().getTitle();
        database.put(compositeKey, enrollment);
        return enrollment;
    }

    @Override
    public Optional<Enrollment> findByEmailandTitle(String email, String title) {
        String compositeKey = email + "-" + title;
        return Optional.ofNullable(database.get(compositeKey));
    }

    @Override
    public Iterable<Enrollment> findAll() {
        return new ArrayList<>(database.values());
    }
}