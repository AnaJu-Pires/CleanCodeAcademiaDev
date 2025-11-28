package br.com.academiadev.infrastructure.ui;

import java.util.Scanner;

import br.com.academiadev.application.usecases.courses.ListCoursesUseCase;
import br.com.academiadev.application.usecases.enrollments.CreateEnrollStudentUseCase;
import br.com.academiadev.application.usecases.enrollments.ListStudentEnrollmentsUseCase;
import br.com.academiadev.application.usecases.enrollments.UpdateEnrollProgressUseCase;
import br.com.academiadev.application.usecases.students.SearchStudentUseCase;
import br.com.academiadev.domain.entities.Course;
import br.com.academiadev.domain.entities.Enrollment;
import br.com.academiadev.domain.entities.Student;
import br.com.academiadev.domain.exceptions.BusinessException;

public class StudentMenu {
    private final CreateEnrollStudentUseCase createEnrollStudentUseCase;
    private final ListCoursesUseCase listCoursesUseCase;
    private final SearchStudentUseCase searchStudentUseCase; 
    private final ListStudentEnrollmentsUseCase listStudentEnrollmentsUseCase;
    private final UpdateEnrollProgressUseCase updateEnrollProgressUseCase;
    private final SupportTicketMenu supportTicketMenu;
    private final Scanner scanner;

    public StudentMenu(CreateEnrollStudentUseCase createEnrollStudentUseCase, ListCoursesUseCase listCoursesUseCase,
                        SearchStudentUseCase searchStudentUseCase, ListStudentEnrollmentsUseCase listStudentEnrollmentsUseCase,
                        UpdateEnrollProgressUseCase updateEnrollProgressUseCase, SupportTicketMenu supportTicketMenu) {
        this.createEnrollStudentUseCase = createEnrollStudentUseCase;
        this.listCoursesUseCase = listCoursesUseCase;
        this.searchStudentUseCase = searchStudentUseCase;
        this.listStudentEnrollmentsUseCase = listStudentEnrollmentsUseCase;
        this.updateEnrollProgressUseCase = updateEnrollProgressUseCase;
        this.supportTicketMenu = supportTicketMenu;
        this.scanner = new Scanner(System.in);
    }

    public void show(String email) {
        while (true) {
            ConsoleUtils.printHeader("Student Menu");
            System.out.println("1. List Available Courses & Enroll");
            System.out.println("2. My Enrollments");
            System.out.println("3. My Profile");
            System.out.println("4. Update Course Progress");
            System.out.println("5. Create new Support Ticket");
            System.out.println("0. Back to Main Menu");
            System.out.print("Option: ");

            String option = scanner.nextLine();

            switch (option) {
                case "1":
                    handleEnrollment(email);
                    ConsoleUtils.waitForEnter(scanner);
                    break;
                case "2":
                    handleMyEnrollments(email);
                    ConsoleUtils.waitForEnter(scanner);
                    break;
                case "3":
                    handleMyProfile(email);
                    ConsoleUtils.waitForEnter(scanner);
                    break;
                case "4":
                    handleUpdateProgress(email);
                    ConsoleUtils.waitForEnter(scanner);
                    break;
                case "5":
                    supportTicketMenu.openTicket(email);
                    ConsoleUtils.waitForEnter(scanner);
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    private void handleEnrollment(String email) {
        Iterable<Course> courses = listCoursesUseCase.execute();
        
        boolean hasCourses = listActiveCourses(courses);

        if (!hasCourses) {
            return; 
        }

        ConsoleUtils.printTitle("Enrolling in a Course");
        ConsoleUtils.printCancelMessage();


        System.out.print("Enter the Course Title to enroll (or leave empty to cancel): ");
        String title = scanner.nextLine();

        if (ConsoleUtils.isExit(title)) {
            return;
        }      

        try {
            createEnrollStudentUseCase.execute(email, title);
            System.out.println("Success! You are now enrolled in " + title);
        } catch (RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private boolean listActiveCourses(Iterable<Course> courses) {
        ConsoleUtils.printTitle("Available Courses");
        boolean hasActiveCourses = false;
        
        for (Course course : courses) {
            if (course.isActive()) {
                hasActiveCourses = true;
                System.out.println("- " + course.getTitle() + 
                                   " | Difficulty: " + course.getDifficultyLevel() + 
                                   " | Duration: " + course.getDurationHours() + "h");
            }
        }
        
        if (!hasActiveCourses) {
            System.out.println("\t No active courses available at the moment.");
        }
        
        return hasActiveCourses;
    }

    private void handleMyEnrollments(String email) {
        ConsoleUtils.printTitle("My enrollments");

        try{
            Iterable<Enrollment> enrollments = listStudentEnrollmentsUseCase.execute(email);
            for (Enrollment enrollment : enrollments) {
                System.out.println("- " + enrollment.getCourse().getTitle() + 
                                   " | Difficulty: " + enrollment.getCourse().getDifficultyLevel() + 
                                   " | Duration: " + enrollment.getCourse().getDurationHours() + "h" +
                                   " | Progress: " + enrollment.getProgressPercentage() + "%");
            }
        } catch (BusinessException e) {
            System.out.println("Error listing enrollments: " + e.getMessage());
        }
    }

    private void handleMyProfile(String email) {
        ConsoleUtils.printTitle("My Profile");
        ConsoleUtils.printCancelMessage();
        try {
            Student student = searchStudentUseCase.execute(email);
            System.out.println("Email: " + email);
            System.out.println("Name: " + student.getName());
            System.out.println("Plan: " + student.getSubscriptionPlan());

        } catch (BusinessException e) {
            System.out.println("Error searching student: " + e.getMessage());
        }
    }

    private void handleUpdateProgress(String email) {
        ConsoleUtils.printTitle("Update Course Progress");
        ConsoleUtils.printCancelMessage();
        System.out.print("Enter the course title: ");
        String title = scanner.nextLine();
        if (ConsoleUtils.isExit(title)) {
            return;
        }

        System.out.print("Add hours completed: ");
        if (!scanner.hasNextInt()) {
            scanner.nextLine(); 
            System.out.println("Invalid input. Operation cancelled.");
            return; 
        }

        
        int hours = scanner.nextInt();
        scanner.nextLine();
        try {
            updateEnrollProgressUseCase.execute(email, title, hours);
            System.out.println("Success! Course progress updated.");
        } catch (BusinessException e) {
            System.out.println("Error updating course progress: " + e.getMessage());
        }
    }
}