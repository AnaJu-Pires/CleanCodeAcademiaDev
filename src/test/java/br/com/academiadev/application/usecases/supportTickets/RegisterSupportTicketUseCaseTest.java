package br.com.academiadev.application.usecases.supportTickets;

import br.com.academiadev.application.repositories.AdminRepository;
import br.com.academiadev.application.repositories.StudentRepository;
import br.com.academiadev.application.repositories.SupportTicketRepository;
import br.com.academiadev.domain.entities.Admin;
import br.com.academiadev.domain.entities.Student;
import br.com.academiadev.domain.entities.SupportTicket;
import br.com.academiadev.domain.enums.SubscriptionPlan;
import br.com.academiadev.domain.exceptions.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RegisterSupportTicketUseCaseTest {

    @Mock
    private SupportTicketRepository ticketRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private AdminRepository adminRepository;

    @InjectMocks
    private RegisterSupportTicketUseCase useCase;

    @Test
    void shouldRegisterTicketForStudent() {
        String email = "student@email.com";
        Student student = new Student("Ana", email, SubscriptionPlan.BASIC);

        when(studentRepository.findByEmail(email)).thenReturn(Optional.of(student));
        when(ticketRepository.save(any(SupportTicket.class))).thenAnswer(i -> i.getArgument(0));

        SupportTicket result = useCase.execute(email, "Help", "Message");

        assertNotNull(result);
        assertEquals(student, result.getAuthor()); 
    }

    @Test
    void shouldRegisterTicketForAdmin() {
        String email = "admin@email.com";
        Admin admin = new Admin("Carlos", email);

        when(studentRepository.findByEmail(email)).thenReturn(Optional.empty());
        when(adminRepository.findByEmail(email)).thenReturn(Optional.of(admin));
        
        when(ticketRepository.save(any(SupportTicket.class))).thenAnswer(i -> i.getArgument(0));

        SupportTicket result = useCase.execute(email, "System Bug", "Server down");

        assertNotNull(result);
        assertEquals(admin, result.getAuthor());
    }

    @Test
    void shouldThrowExceptionWhenUserNotFoundInBothRepositories() {
        String email = "unknown@email.com";
        
        when(studentRepository.findByEmail(email)).thenReturn(Optional.empty());
        when(adminRepository.findByEmail(email)).thenReturn(Optional.empty());

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            useCase.execute(email, "Title", "Message");
        });

        assertEquals("User not found with email: " + email, exception.getMessage());
    }
}