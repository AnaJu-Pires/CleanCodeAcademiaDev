package br.com.academiadev.infrastructure.persistence;

import java.util.LinkedList;
import java.util.List;
import br.com.academiadev.application.repositories.SupportTicketRepository;
import br.com.academiadev.domain.entities.SupportTicket;

public class SupportTicketRepositoryInMemory implements SupportTicketRepository {
    
    private final List<SupportTicket> database = new LinkedList<>();

    @Override
    public SupportTicket save(SupportTicket supportTicket) {
        database.add(supportTicket);
        return supportTicket;
    }

    @Override
    public Iterable<SupportTicket> findAllOrderedByCreation() {
        return database; 
    }
}