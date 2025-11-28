package br.com.academiadev.infrastructure.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import br.com.academiadev.application.usecases.supportTickets.ListSupportTicketsUseCase;
import br.com.academiadev.application.usecases.supportTickets.RegisterSupportTicketUseCase;
import br.com.academiadev.application.usecases.supportTickets.ResolveSupportTicketUseCase;
import br.com.academiadev.domain.entities.SupportTicket;

public class SupportTicketMenu {
    private final RegisterSupportTicketUseCase registerSupportTicketUseCase;
    private final ListSupportTicketsUseCase listSupportTicketsUseCase;
    private final  ResolveSupportTicketUseCase resolveSupportTicketUseCase;
    private final Scanner scanner;

    public SupportTicketMenu(RegisterSupportTicketUseCase registerSupportTicketUseCase, ListSupportTicketsUseCase listSupportTicketsUseCase, ResolveSupportTicketUseCase resolveSupportTicketUseCase) {
        this.registerSupportTicketUseCase = registerSupportTicketUseCase;
        this.listSupportTicketsUseCase = listSupportTicketsUseCase;
        this.resolveSupportTicketUseCase = resolveSupportTicketUseCase;
        this.scanner = new Scanner(System.in);
    }

    public void openTicket(String email) {
        while (true) {
            ConsoleUtils.printHeader("Support Ticket Menu");
            System.out.println("1. Register new Support Ticket");
            System.out.println("0. Back to Menu");
            System.out.print("Option: ");

            String option = scanner.nextLine();

            switch (option) {
                case "1":
                    getSupportTicket(email);
                    ConsoleUtils.waitForEnter(scanner);
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    private void getSupportTicket(String email) {
        ConsoleUtils.printTitle("Register New Support Ticket");
        ConsoleUtils.printCancelMessage();

        System.out.print("Title: ");
        String title = scanner.nextLine();
        if (ConsoleUtils.isExit(title)) return;

        System.out.print("Message: ");
        String message = scanner.nextLine();
        if (ConsoleUtils.isExit(message)) return; 

        try {
            registerSupportTicketUseCase.execute(email, title, message);
            System.out.println("\nTicket registered successfully!"); 
        } catch (RuntimeException e) {
            System.out.println("\nError registering ticket: " + e.getMessage());
        }
    }

    public void resolveTicket() {
        ConsoleUtils.printTitle("Support Ticket Queue");

        Iterable<SupportTicket> allTickets = listSupportTicketsUseCase.execute();
        List<SupportTicket> openTickets = new ArrayList<>();
        
        for (SupportTicket ticket : allTickets) {
            if (!ticket.isResolved()) { 
                openTickets.add(ticket);
            }
        }

        if (openTickets.isEmpty()) {
            System.out.println("No open tickets to resolve. Great job!");
            ConsoleUtils.waitForEnter(scanner);
            return;
        }


        while (!openTickets.isEmpty()) {
            SupportTicket currentTicket = openTickets.get(0);
            int remaining = openTickets.size() - 1; 

            System.out.println("\n------------------------------------------------");
            System.out.println("Ticket: " + currentTicket.getTitle());
            System.out.println("Author: " + currentTicket.getAuthor().getName());
            System.out.println("Message: " + currentTicket.getMessage());
            System.out.println("Date: " + currentTicket.getCreatedAt());
            System.out.println("------------------------------------------------");
            System.out.println("Tickets remaining in queue: " + remaining);
            
            System.out.println("\nOptions: [Y] Resolve | [N] Skip (Next) | [0] Exit");
            System.out.print("Action: ");
            String action = scanner.nextLine();

            if (action.equals("0")) {
                return;
            }

            if (action.equalsIgnoreCase("Y")) {

                System.out.print("Enter solution/answer: ");
                String answer = scanner.nextLine();

                try {
                    resolveSupportTicketUseCase.execute(currentTicket, answer);
                    System.out.println("Ticket resolved successfully!");
                    
                    openTickets.remove(0); 
                } catch (RuntimeException e) {
                    System.out.println("Error: " + e.getMessage());
                }

            } else if (action.equalsIgnoreCase("N")) {
                System.out.println("Skipping...");
                openTickets.remove(0); 
            } else {
                System.out.println("Invalid option.");
            }
        }
        
        System.out.println("\nAll tickets processed!");
    }
}


  
