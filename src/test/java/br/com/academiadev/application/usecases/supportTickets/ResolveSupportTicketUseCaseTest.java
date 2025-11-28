package br.com.academiadev.application.usecases.supportTickets;

import br.com.academiadev.application.repositories.SupportTicketRepository;
import br.com.academiadev.domain.entities.Student;
import br.com.academiadev.domain.entities.SupportTicket;
import br.com.academiadev.domain.enums.SubscriptionPlan;
import br.com.academiadev.domain.exceptions.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ResolveSupportTicketUseCaseTest {

    @Mock
    private SupportTicketRepository repository;

    @InjectMocks
    private ResolveSupportTicketUseCase useCase;

    @Test
    void shouldResolveTicketSuccessfully() {
        Student author = new Student("John", "john@email.com", SubscriptionPlan.BASIC);
        SupportTicket ticket = new SupportTicket("Bug", "Error on login", author);
        String answer = "Fixed in patch 1.2";


        useCase.execute(ticket, answer);


        assertTrue(ticket.isResolved()); 
        assertEquals(answer, ticket.getAnswer());
        verify(repository, times(1)).save(ticket);
    }

    @Test
    void shouldThrowExceptionWhenAnswerIsInvalid() {
        Student author = new Student("John", "john@email.com", SubscriptionPlan.BASIC);
        SupportTicket ticket = new SupportTicket("Bug", "Error on login", author);

        assertThrows(BusinessException.class, () -> {
            useCase.execute(ticket, null);
        });

        assertThrows(BusinessException.class, () -> {
            useCase.execute(ticket, "");
        });

        verify(repository, never()).save(any());
        assertFalse(ticket.isResolved()); 
    }
}