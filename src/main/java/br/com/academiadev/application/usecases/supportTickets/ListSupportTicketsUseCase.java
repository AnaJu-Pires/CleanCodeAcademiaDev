package br.com.academiadev.application.usecases.supportTickets;

import br.com.academiadev.application.repositories.SupportTicketRepository;
import br.com.academiadev.domain.entities.SupportTicket;

public class ListSupportTicketsUseCase {

    private final SupportTicketRepository repository;

    public ListSupportTicketsUseCase(SupportTicketRepository repository) {
        this.repository = repository;
    }

    public Iterable<SupportTicket> execute() {
        return repository.findAllOrderedByCreation();
    }
}