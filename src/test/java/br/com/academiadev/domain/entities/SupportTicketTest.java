package br.com.academiadev.domain.entities;

import br.com.academiadev.domain.enums.SubscriptionPlan;
import br.com.academiadev.domain.exceptions.BusinessException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SupportTicketTest {

    @Test
    void shouldCreateTicketSuccessfully() {
        Student author = new Student("Ana", "ana@email.com", SubscriptionPlan.BASIC);
        SupportTicket ticket = new SupportTicket("Login Error", "I cannot login", author);

        assertEquals("Login Error", ticket.getTitle());
        assertEquals("I cannot login", ticket.getMessage());
        assertEquals(author, ticket.getAuthor());
        assertNotNull(ticket.getCreatedAt());
        assertFalse(ticket.isResolved());
        assertNull(ticket.getAnswer());
    }

    @Test
    void shouldThrowExceptionWhenTitleIsInvalid() {
        Student author = new Student("Ana", "ana@email.com", SubscriptionPlan.BASIC);

        assertThrows(BusinessException.class, () -> {
            new SupportTicket(null, "Message", author);
        });

        assertThrows(BusinessException.class, () -> {
            new SupportTicket("", "Message", author);
        });
    }

    @Test
    void shouldThrowExceptionWhenMessageIsInvalid() {
        Student author = new Student("Ana", "ana@email.com", SubscriptionPlan.BASIC);

        assertThrows(BusinessException.class, () -> {
            new SupportTicket("Title", null, author);
        });

        assertThrows(BusinessException.class, () -> {
            new SupportTicket("Title", "", author);
        });
    }

    @Test
    void shouldThrowExceptionWhenAuthorIsNull() {
        assertThrows(BusinessException.class, () -> {
            new SupportTicket("Title", "Message", null);
        });
    }

    @Test
    void shouldResolveTicketWithAnswer() {
        Student author = new Student("Ana", "ana@email.com", SubscriptionPlan.BASIC);
        SupportTicket ticket = new SupportTicket("Title", "Message", author);

        String solution = "Reset your password.";
        ticket.resolve(solution);

        assertTrue(ticket.isResolved());
        assertEquals(solution, ticket.getAnswer());
    }

    @Test
    void shouldReopenTicket() {
        Student author = new Student("Ana", "ana@email.com", SubscriptionPlan.BASIC);
        SupportTicket ticket = new SupportTicket("Title", "Message", author);

        ticket.resolve("Fixed");
        assertTrue(ticket.isResolved());

        ticket.reopen();
        assertFalse(ticket.isResolved());
    }

    @Test
    void shouldThrowExceptionWhenResolvingWithoutAnswer() {
        Student author = new Student("Ana", "ana@email.com", SubscriptionPlan.BASIC);
        SupportTicket ticket = new SupportTicket("Title", "Message", author);

        BusinessException exNull = assertThrows(BusinessException.class, () -> ticket.resolve(null));
        assertEquals("To resolve a ticket, you must provide an answer.", exNull.getMessage());

        assertThrows(BusinessException.class, () -> ticket.resolve(""));
        
        assertThrows(BusinessException.class, () -> ticket.resolve("   "));
    }
}