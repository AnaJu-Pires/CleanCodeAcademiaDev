package br.com.academiadev.application.usecases.supportTickets;

import br.com.academiadev.application.repositories.AdminRepository;
import br.com.academiadev.application.repositories.StudentRepository;
import br.com.academiadev.application.repositories.SupportTicketRepository;
import br.com.academiadev.domain.entities.SupportTicket;
import br.com.academiadev.domain.entities.User;
import br.com.academiadev.domain.exceptions.BusinessException;

public class RegisterSupportTicketUseCase {
    
    private final SupportTicketRepository ticketRepository;
    private final StudentRepository studentRepository;
    private final AdminRepository adminRepository;
    
    public RegisterSupportTicketUseCase(SupportTicketRepository ticketRepository, 
                                        StudentRepository studentRepository,
                                        AdminRepository adminRepository) {
        this.ticketRepository = ticketRepository;
        this.studentRepository = studentRepository;
        this.adminRepository = adminRepository;
    }

    public SupportTicket execute(String email, String title, String message) {
        User author = findUserByEmail(email);

        SupportTicket newTicket = new SupportTicket(title, message, author);

        return ticketRepository.save(newTicket);
    }

    private User findUserByEmail(String email) {
        var student = studentRepository.findByEmail(email);
        if (student.isPresent()) {
            return student.get();
        }

        var admin = adminRepository.findByEmail(email);
        if (admin.isPresent()) {
            return admin.get();
        }

        throw new BusinessException("User not found with email: " + email);
    }
}