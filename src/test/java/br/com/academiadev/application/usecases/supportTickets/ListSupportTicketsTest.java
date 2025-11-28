package br.com.academiadev.application.usecases.supportTickets;

import br.com.academiadev.application.repositories.SupportTicketRepository;
import br.com.academiadev.domain.entities.Student;
import br.com.academiadev.domain.entities.SupportTicket;
import br.com.academiadev.domain.enums.SubscriptionPlan;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ListSupportTicketsTest {

    @Mock
    private SupportTicketRepository repository;

    @InjectMocks
    private ListSupportTicketsUseCase useCase;

    @Test
    void shouldReturnAllTicketsOrderedByCreation() {
        Student student = new Student("Ana", "ana@email.com", SubscriptionPlan.BASIC);
        SupportTicket t1 = new SupportTicket("First Issue", "Msg 1", student);
        SupportTicket t2 = new SupportTicket("Second Issue", "Msg 2", student);

        when(repository.findAllOrderedByCreation()).thenReturn(Arrays.asList(t1, t2));

        Iterable<SupportTicket> result = useCase.execute();

        assertNotNull(result);
        verify(repository, times(1)).findAllOrderedByCreation();
    }

    @Test
    void shouldReturnEmptyWhenNoTicketsFound() {
        when(repository.findAllOrderedByCreation()).thenReturn(Collections.emptyList());

        Iterable<SupportTicket> result = useCase.execute();

        assertNotNull(result);
        assertFalse(result.iterator().hasNext());
        verify(repository, times(1)).findAllOrderedByCreation();
    }
}