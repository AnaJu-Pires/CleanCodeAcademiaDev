package br.com.academiadev.application.repositories;

import br.com.academiadev.domain.entities.SupportTicket;

public interface SupportTicketRepository {
    SupportTicket save(SupportTicket supportTicket);
    Iterable<SupportTicket> findAllOrderedByCreation();
}
