package br.com.academiadev.infrastructure.ui;

import br.com.academiadev.application.usecases.reports.GenerateReportsUseCase;
import br.com.academiadev.domain.entities.Course;
import br.com.academiadev.domain.entities.Student;
import br.com.academiadev.domain.enums.DifficultyLevel;
import br.com.academiadev.domain.enums.SubscriptionPlan;
import br.com.academiadev.infrastructure.utils.CsvExporter;

import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class ReportsMenu {

    private final GenerateReportsUseCase reportsUseCase;
    private final Scanner scanner;

    public ReportsMenu(GenerateReportsUseCase reportsUseCase) {
        this.reportsUseCase = reportsUseCase;
        this.scanner = new Scanner(System.in);
    }

    public void showMenu() {
        while (true) {
            ConsoleUtils.printHeader("System Reports & Analytics");
            System.out.println("1. List Courses by Difficulty Level (Filter)");
            System.out.println("2. List Unique Instructors (Distinct)");
            System.out.println("3. Group Students by Plan (Grouping)");
            System.out.println("4. Calculate Overall Progress Average (Average)");
            System.out.println("5. Find Most Engaged Student (Max)");
            System.out.println("6. Export Data to CSV (Reflection)");
            System.out.println("0. Back");
            System.out.print("Option: ");

            String option = scanner.nextLine();

            switch (option) {
                case "1":
                    handleCoursesByDifficulty();
                    break;
                case "2":
                    handleUniqueInstructors();
                    break;
                case "3":
                    handleStudentsByPlan();
                    break;
                case "4":
                    handleAverageProgress();
                    break;
                case "5":
                    handleMostEngagedStudent();
                    break;
                case "6":
                    handleExportMenu(); 
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Invalid option.");
            }
            
            ConsoleUtils.waitForEnter(scanner);
        }
    }



    private void handleCoursesByDifficulty() {
        System.out.println("\nSelect Difficulty: [1] Beginner | [2] Intermediate | [3] Advanced");
        String input = scanner.nextLine();
        DifficultyLevel level;

        if (input.equals("1")) level = DifficultyLevel.BEGINNER;
        else if (input.equals("2")) level = DifficultyLevel.INTERMEDIATE;
        else if (input.equals("3")) level = DifficultyLevel.ADVANCED;
        else {
            System.out.println("Invalid difficulty.");
            return;
        }

        List<Course> courses = reportsUseCase.getCoursesByDifficulty(level);
        System.out.println("\n--- Courses (" + level + ") ---");
        if (courses.isEmpty()) System.out.println("No courses found.");
        courses.forEach(c -> System.out.println("- " + c.getTitle() + " (" + c.getDurationHours() + "h)"));
    }

    private void handleUniqueInstructors() {
        System.out.println("\n--- Instructor List ---");
        List<String> instructors = reportsUseCase.getUniqueInstructors();
        instructors.forEach(name -> System.out.println("🎓 " + name));
    }

    private void handleStudentsByPlan() {
        System.out.println("\n--- Students Grouped by Plan ---");
        Map<SubscriptionPlan, List<Student>> grouped = reportsUseCase.groupStudentsByPlan();

        grouped.forEach((plan, students) -> {
            System.out.println("\nPlan: " + plan);
            students.forEach(s -> System.out.println("  - " + s.getName() + " (" + s.getEmail() + ")"));
        });
    }

    private void handleAverageProgress() {
        double avg = reportsUseCase.calculateOverallProgress();
        System.out.printf("\n📊 Overall System Progress Average: %.2f%%\n", avg);
    }

    private void handleMostEngagedStudent() {
        Student topStudent = reportsUseCase.getMostEngagedStudent();
        if (topStudent != null) {
            System.out.println("\n🏆 Most Engaged Student:");
            System.out.println("Name: " + topStudent.getName());
            System.out.println("Email: " + topStudent.getEmail());
            System.out.println("Plan: " + topStudent.getSubscriptionPlan());
        } else {
            System.out.println("No student data available.");
        }
    }

    private void handleExportMenu() {
        System.out.println("\n--- Export to CSV ---");
        System.out.println("1. Export All Courses");
        System.out.println("2. Export All Students");
        System.out.print("Choose entity to export: ");
        String choice = scanner.nextLine();

        if (choice.equals("1")) {
            List<Course> courses = reportsUseCase.getAllCourses();
            CsvExporter.exportToCsv(courses, "courses_export.csv");
        } else if (choice.equals("2")) {
            List<Student> students = reportsUseCase.getAllStudents();
            CsvExporter.exportToCsv(students, "students_export.csv");
        } else {
            System.out.println("Invalid export option.");
        }
    }
}