package br.com.academiadev.infrastructure.persistence;

import br.com.academiadev.domain.entities.Student;
import br.com.academiadev.domain.entities.SupportTicket;
import br.com.academiadev.domain.enums.SubscriptionPlan;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SupportTicketRepositoryInMemoryTest {

    @Test
    void shouldReturnTicketsOrderedByCreationDate() throws InterruptedException {
        SupportTicketRepositoryInMemory repository = new SupportTicketRepositoryInMemory();
        Student student = new Student("User", "user@mail.com", SubscriptionPlan.BASIC);

        SupportTicket firstTicket = new SupportTicket("Z-Issue (First)", "Message 1", student);
        
        Thread.sleep(10); 
        
        SupportTicket secondTicket = new SupportTicket("A-Issue (Second)", "Message 2", student);

        repository.save(secondTicket); 
        repository.save(firstTicket);

        Iterable<SupportTicket> result = repository.findAllOrderedByCreation();
        List<SupportTicket> list = new ArrayList<>();
        result.forEach(list::add);

        assertEquals(2, list.size());
        
        assertEquals(firstTicket.getTitle(), list.get(0).getTitle());
        assertEquals(secondTicket.getTitle(), list.get(1).getTitle());
    }

    @Test
    void shouldReturnEmptyWhenNoTickets() {
        SupportTicketRepositoryInMemory repository = new SupportTicketRepositoryInMemory();
        
        Iterable<SupportTicket> result = repository.findAllOrderedByCreation();
        
        assertFalse(result.iterator().hasNext());
    }
}