package br.com.academiadev.application.usecases.supportTickets;

import br.com.academiadev.application.repositories.SupportTicketRepository;
import br.com.academiadev.domain.entities.SupportTicket;

public class ResolveSupportTicketUseCase {

    private final SupportTicketRepository repository;

    public ResolveSupportTicketUseCase(SupportTicketRepository repository) {
        this.repository = repository;
    }

    public void execute(SupportTicket ticket, String answer) {
        ticket.resolve(answer);
        repository.save(ticket);
    }
}