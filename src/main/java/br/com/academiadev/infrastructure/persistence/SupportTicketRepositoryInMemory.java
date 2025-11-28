package br.com.academiadev.infrastructure.persistence;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

import br.com.academiadev.application.repositories.SupportTicketRepository;
import br.com.academiadev.domain.entities.SupportTicket;

public class SupportTicketRepositoryInMemory implements SupportTicketRepository {
    private final Map<String, SupportTicket> database = new HashMap<>();

    @Override
    public SupportTicket save(SupportTicket supportTicket) {
        database.put(supportTicket.getTitle(), supportTicket);
        return supportTicket;
    }

    @Override
    public Iterable<SupportTicket> findAllOrderedByCreation() {
        return database.values().stream()
            // Ordena pela data de criação (do mais antigo para o mais novo)
            .sorted(Comparator.comparing(SupportTicket::getCreatedAt))
            .collect(Collectors.toList());
    }
}
