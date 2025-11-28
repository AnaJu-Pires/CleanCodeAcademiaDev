package br.com.academiadev.application.usecases.admins;

import br.com.academiadev.application.repositories.AdminRepository;
import br.com.academiadev.domain.entities.Admin;
import br.com.academiadev.domain.exceptions.BusinessException;

public class SearchAdminUseCase {
    private final AdminRepository repository;

    public SearchAdminUseCase(AdminRepository repository) {
        this.repository = repository;
    }

    public Admin execute(String email) {
        return repository.findByEmail(email)
                .orElseThrow(() -> new BusinessException("Admin not found"));
    }
}

