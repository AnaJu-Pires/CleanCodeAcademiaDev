package br.com.academiadev.main;

import br.com.academiadev.application.usecases.enrollments.CreateEnrollStudentUseCase;
import br.com.academiadev.application.usecases.admins.RegisterAdminUseCase;
import br.com.academiadev.application.usecases.courses.CreateCourseUseCase;
import br.com.academiadev.application.usecases.courses.InactivateCourseUseCase;
import br.com.academiadev.application.usecases.enrollments.UpdateEnrollProgressUseCase;
import br.com.academiadev.application.usecases.students.RegisterStudentUseCase;
import br.com.academiadev.application.usecases.supportTickets.RegisterSupportTicketUseCase;
import br.com.academiadev.application.usecases.supportTickets.ResolveSupportTicketUseCase;
import br.com.academiadev.domain.entities.Course;
import br.com.academiadev.domain.entities.Student;
import br.com.academiadev.domain.entities.SupportTicket;
import br.com.academiadev.domain.enums.DifficultyLevel;
import br.com.academiadev.domain.enums.SubscriptionPlan;
import com.github.javafaker.Faker;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class InitialData {

    private final CreateCourseUseCase createCourseUseCase;
    private final InactivateCourseUseCase inactivateCourseUseCase;
    private final RegisterStudentUseCase registerStudentUseCase;
    private final RegisterAdminUseCase registerAdminUseCase;

    private final CreateEnrollStudentUseCase createEnrollStudentUseCase;
    private final UpdateEnrollProgressUseCase updateEnrollProgressUseCase;
    private final RegisterSupportTicketUseCase registerSupportTicketUseCase;
    private final ResolveSupportTicketUseCase resolveSupportTicketUseCase;

    private final Faker faker;
    private final Random random;

    public InitialData(
            CreateCourseUseCase createCourseUseCase,
            InactivateCourseUseCase inactivateCourseUseCase,
            RegisterStudentUseCase registerStudentUseCase,
            RegisterAdminUseCase registerAdminUseCase,
            CreateEnrollStudentUseCase createEnrollStudentUseCase,
            UpdateEnrollProgressUseCase updateEnrollProgressUseCase,
            RegisterSupportTicketUseCase registerSupportTicketUseCase,
            ResolveSupportTicketUseCase resolveSupportTicketUseCase
    ) {
        this.createCourseUseCase = createCourseUseCase;
        this.inactivateCourseUseCase = inactivateCourseUseCase;
        this.registerStudentUseCase = registerStudentUseCase;
        this.registerAdminUseCase = registerAdminUseCase;
        this.createEnrollStudentUseCase = createEnrollStudentUseCase;
        this.updateEnrollProgressUseCase = updateEnrollProgressUseCase;
        this.registerSupportTicketUseCase = registerSupportTicketUseCase;
        this.resolveSupportTicketUseCase = resolveSupportTicketUseCase;

        this.faker = new Faker(new Locale("pt-BR"));
        this.random = new Random();
    }

    public void populate() {
        System.out.println("Generating initial data...");
        

        List<Course> allCourses = new ArrayList<>();
        List<Student> allStudents = new ArrayList<>();

        try {
            System.out.print("Creating Courses... ");
            for (int i = 0; i < 20; i++) {
                String title = faker.educator().course() + " " + faker.programmingLanguage().name();
                String description = faker.lorem().sentence(10);
                String instructor = faker.name().fullName();
                int hours = faker.number().numberBetween(10, 120);
                DifficultyLevel level = getRandomDifficulty();

                try {
                    Course created = createCourseUseCase.execute(title, description, instructor, hours, level);
                    
                    if (random.nextDouble() < 0.3) {
                        inactivateCourseUseCase.execute(created.getTitle());
                    } else {
                        allCourses.add(created);
                    }
                } catch (Exception ignored) { }
            }
            System.out.println("Done.");


            System.out.print("Creating Students... ");
            for (int i = 0; i < 15; i++) {
                String name = faker.name().fullName();
                String email = name.toLowerCase().replace(" ", ".") + random.nextInt(1000) + "@example.com";
                SubscriptionPlan plan = getRandomSubscriptionPlan();

                try {
                    Student s = registerStudentUseCase.execute(name, email, plan);
                    allStudents.add(s);
                } catch (Exception ignored) { }
            }
            try {
                Student s = registerStudentUseCase.execute("student", "student@example.com", SubscriptionPlan.PREMIUM);
                allStudents.add(s);
            } catch (Exception ignored) {}
            System.out.println("Done.");
            


            System.out.print("Creating Admins... ");
            for (int i = 0; i < 5; i++) {
                String name = faker.name().fullName();
                String email = name.toLowerCase().replace(" ", ".") + "@example.com";
                try {
                    registerAdminUseCase.execute(name, email);
                } catch (Exception ignored) { }
            }
            registerAdminUseCase.execute("admin", "admin@example.com");
            System.out.println("Done.");


            System.out.print("Enrolling Students & Simulating Progress... ");
            if (!allCourses.isEmpty() && !allStudents.isEmpty()) {
                for (Student student : allStudents) {
                    int enrollCount = random.nextInt(4) + 1;
                    
                    for (int k = 0; k < enrollCount; k++) {
                        Course randomCourse = allCourses.get(random.nextInt(allCourses.size()));
                        try {

                            createEnrollStudentUseCase.execute(student.getEmail(), randomCourse.getTitle());

                            if (random.nextBoolean()) { 
                                int maxHours = randomCourse.getDurationHours();
                                int watched = random.nextInt(maxHours + 1); 
                                
                                updateEnrollProgressUseCase.execute(student.getEmail(), randomCourse.getTitle(), watched);
                            }
                        } catch (Exception ignored) { 
                        }
                    }
                }
            }
            System.out.println("Done.");


            System.out.print("Generating Support Tickets... ");
            if (!allStudents.isEmpty()) {
                for (Student student : allStudents) {
                    if (random.nextDouble() < 0.4) {
                        String title = "Help with " + faker.programmingLanguage().name();
                        String message = faker.lorem().paragraph();

                        try {
                            SupportTicket ticket = registerSupportTicketUseCase.execute(student.getEmail(), title, message);

                            if (random.nextDouble() < 0.7) {
                                String answer = "Solved! " + faker.lorem().sentence();
                                resolveSupportTicketUseCase.execute(ticket, answer);
                            }
                        } catch (Exception ignored) {}
                    }
                }
            }
            System.out.println("Done.");

            System.out.println("\n✅ Initial data generated successfully!");

        } catch (Exception e) {
            System.err.println("Fatal error generating data: " + e.getMessage());
            e.printStackTrace();
        }

        
    }

    private DifficultyLevel getRandomDifficulty() {
        DifficultyLevel[] levels = DifficultyLevel.values();
        return levels[random.nextInt(levels.length)];
    }

    private SubscriptionPlan getRandomSubscriptionPlan() {
        SubscriptionPlan[] plans = SubscriptionPlan.values();
        return plans[random.nextInt(plans.length)];
    }
}