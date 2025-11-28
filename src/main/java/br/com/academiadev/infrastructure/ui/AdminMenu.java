package br.com.academiadev.infrastructure.ui;

import java.util.Scanner;
public class AdminMenu {

    private final CourseMenu courseMenu;
    private final UserManagementMenu userMenu;
    private final ReportsMenu reportsMenu;
    private final SupportTicketMenu supportTicketMenu;
    private final Scanner scanner;

    public AdminMenu(CourseMenu courseMenu, UserManagementMenu userMenu, ReportsMenu reportsMenu, SupportTicketMenu supportTicketMenu) {
        this.courseMenu = courseMenu;
        this.userMenu = userMenu;
        this.reportsMenu = reportsMenu;
        this.supportTicketMenu = supportTicketMenu;
        this.scanner = new Scanner(System.in);
    }

    public void show(String email) {
        while (true) {
            System.out.println("\nAdmin Dashboard");
            System.out.println("1. Manage Courses");
            System.out.println("2. Manage Users");
            System.out.println("3. Analytics Reports");
            System.out.println("4. Open Support Ticket");
            System.out.println("5. Resolve Support Ticket");
            System.out.println("0. Back to Main Menu");
            System.out.print("Option: ");

            String option = scanner.nextLine();

            switch (option) {
                case "1":
                    courseMenu.showMenu();
                    break;
                case "2":
                    userMenu.showMenu();
                    break;
                case "3":
                    reportsMenu.showMenu();
                    break;
                case "4":
                    supportTicketMenu.openTicket(email);
                    ConsoleUtils.waitForEnter(scanner);
                    break;
                case "5":
                    supportTicketMenu.resolveTicket();
                    ConsoleUtils.waitForEnter(scanner);
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }
}