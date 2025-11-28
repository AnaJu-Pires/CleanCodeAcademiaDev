package br.com.academiadev.infrastructure.ui;

import java.util.Scanner;

import br.com.academiadev.application.usecases.admins.SearchAdminUseCase;
import br.com.academiadev.application.usecases.students.SearchStudentUseCase;
import br.com.academiadev.domain.entities.Admin;
import br.com.academiadev.domain.entities.Student;
import br.com.academiadev.domain.exceptions.BusinessException;

public class MainMenu {

    private final AdminMenu adminMenu;
    private final StudentMenu studentMenu;
    private final RegisterMenu registerMenu;
    
    private final SearchStudentUseCase searchStudentUseCase;
    private final SearchAdminUseCase searchAdminUseCase;
    
    private final Scanner scanner;

    public MainMenu(AdminMenu adminMenu, 
                    RegisterMenu registerMenu, 
                    StudentMenu studentMenu,
                    SearchStudentUseCase searchStudentUseCase,
                    SearchAdminUseCase searchAdminUseCase) {
        this.adminMenu = adminMenu;
        this.registerMenu = registerMenu;
        this.studentMenu = studentMenu;
        this.searchStudentUseCase = searchStudentUseCase;
        this.searchAdminUseCase = searchAdminUseCase;
        this.scanner = new Scanner(System.in);
    }

    public void show() {
        while (true) {
            System.out.println("\nWelcome to AcademiaDev");
            System.out.println("1. Admin Access");
            System.out.println("2. Student Access");
            System.out.println("3. Register");
            System.out.println("0. Exit");
            System.out.print("Option: ");

            String option = scanner.nextLine();

            switch (option) {
                case "1":
                    handleAdminLogin();
                    break;
                case "2":
                    handleStudentLogin();
                    break;
                case "3":
                    registerMenu.show();
                    break;
                case "0":
                    System.out.println("See you next time!");
                    return;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    private void handleAdminLogin() {
        ConsoleUtils.printTitle("Admin Login");
        ConsoleUtils.printCancelMessage();

        System.out.print("Enter Admin Email: ");
        String email = scanner.nextLine();

        if (ConsoleUtils.isExit(email)) {
            return;
        }

        try {
            Admin admin = searchAdminUseCase.execute(email);
            System.out.println("Welcome, Admin " + admin.getName() + "!");
            adminMenu.show(email); 
        } catch (BusinessException e) {
            System.out.println("Access Denied: Admin email not found.");
        }

        
    }

    private void handleStudentLogin() {
        ConsoleUtils.printTitle("Student Login");
        ConsoleUtils.printCancelMessage();

        System.out.print("Enter Student Email: ");
        String email = scanner.nextLine();

        if (ConsoleUtils.isExit(email)) {
            return;
        }

        try {
            Student student = searchStudentUseCase.execute(email);
            System.out.println("Welcome, Student " + student.getName() + "!");
            studentMenu.show(email); 
        } catch (BusinessException e) {
            System.out.println("Access Denied: Student email not found.");
        }
    }
}