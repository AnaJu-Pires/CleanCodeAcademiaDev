package br.com.academiadev.domain.entities;

import br.com.academiadev.domain.exceptions.BusinessException;
import java.time.LocalDateTime;

public class SupportTicket {
    private String title;
    private String message;
    private User author;
    private LocalDateTime createdAt;
    private boolean isResolved;
    private String answer;

    public SupportTicket(String title, String message, User author) {
        validateTitle(title);
        validateMessage(message);
        validateAuthor(author);

        this.title = title;
        this.message = message;
        this.author = author;
        this.createdAt = LocalDateTime.now();
        this.isResolved = false; 
    }

    public void resolve(String answer) {
        if (answer == null || answer.trim().isEmpty()) {
            throw new BusinessException("To resolve a ticket, you must provide an answer.");
        }
        this.answer = answer;
        this.isResolved = true;
    }

    public void reopen() {
        this.isResolved = false;
    }

    private void validateTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new BusinessException("The ticket title cannot be empty.");
        }
    }

    private void validateMessage(String message) {
        if (message == null || message.trim().isEmpty()) {
            throw new BusinessException("The ticket message cannot be empty.");
        }
    }

    private void validateAuthor(User author) {
        if (author == null) {
            throw new BusinessException("The ticket author cannot be null.");
        }
    }

    public String getTitle() {
        return title;
    }

    public String getMessage() {
        return message;
    }

    public User getAuthor() {
        return author;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public boolean isResolved() {
        return isResolved;
    }

    public String getAnswer() {
        return answer;
    }
}