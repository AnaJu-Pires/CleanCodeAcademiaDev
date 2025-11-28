package br.com.academiadev.main;

import br.com.academiadev.infrastructure.persistence.*;
import br.com.academiadev.infrastructure.ui.*;
import br.com.academiadev.application.usecases.admins.*;
import br.com.academiadev.application.usecases.courses.*;
import br.com.academiadev.application.usecases.enrollments.CreateEnrollStudentUseCase;
import br.com.academiadev.application.usecases.enrollments.ListStudentEnrollmentsUseCase;
import br.com.academiadev.application.usecases.enrollments.UpdateEnrollProgressUseCase;
import br.com.academiadev.application.usecases.reports.GenerateReportsUseCase;
import br.com.academiadev.application.usecases.students.*;
import br.com.academiadev.application.usecases.supportTickets.ListSupportTicketsUseCase;
import br.com.academiadev.application.usecases.supportTickets.RegisterSupportTicketUseCase;
import br.com.academiadev.application.usecases.supportTickets.ResolveSupportTicketUseCase;

public class Main {
    public static void main(String[] args) {
        
        var courseRepo = new CourseRepositoryInMemory();
        var studentRepo = new StudentRepositoryInMemory();
        var adminRepo = new AdminRepositoryInMemory();
        var enrollmentRepo = new EnrollmentRepositoryInMemory();
        var supportTicketRepo = new SupportTicketRepositoryInMemory();


        var createCourseUseCase = new CreateCourseUseCase(courseRepo);
        var listCoursesUseCase = new ListCoursesUseCase(courseRepo);
        var searchCourseUseCase = new SearchCourseUseCase(courseRepo);
        var updateCourseUseCase = new UpdateCourseUseCase(courseRepo);
        var inactivateCourseUseCase = new InactivateCourseUseCase(courseRepo);
        var activateCourseUseCase = new ActivateCourseUseCase(courseRepo);

        var registerStudentUseCase = new RegisterStudentUseCase(studentRepo);
        var listStudentsUseCase = new ListStudentsUseCase(studentRepo);
        var changeStudentPlanUseCase = new ChangeStudentPlanUseCase(studentRepo);
        var searchStudentUseCase = new SearchStudentUseCase(studentRepo);

        var registerAdminUseCase = new RegisterAdminUseCase(adminRepo);
        var listAdminsUseCase = new ListAdminsUseCase(adminRepo);
        var searchAdminUseCase = new SearchAdminUseCase(adminRepo);

        var enrollStudentUseCase = new CreateEnrollStudentUseCase(enrollmentRepo, studentRepo, courseRepo);
        var listEnrollmentsUseCase = new ListStudentEnrollmentsUseCase(studentRepo);
        var updateEnrollProgressUseCase = new UpdateEnrollProgressUseCase(enrollmentRepo);
        var createEnrollStudentUseCase = new CreateEnrollStudentUseCase(enrollmentRepo, studentRepo, courseRepo);

        var registerSupportTicketUseCase = new RegisterSupportTicketUseCase(supportTicketRepo, studentRepo, adminRepo);
        var listSupportTicketsUseCase = new ListSupportTicketsUseCase(supportTicketRepo);
        var resolveSupportTicketUseCase = new ResolveSupportTicketUseCase(supportTicketRepo);

        var reportsUseCase = new GenerateReportsUseCase(listStudentsUseCase, listCoursesUseCase);
        


        var initialData = new InitialData(
    createCourseUseCase, 
    inactivateCourseUseCase, 
    registerStudentUseCase, 
    registerAdminUseCase,
    createEnrollStudentUseCase,    
    updateEnrollProgressUseCase,   
    registerSupportTicketUseCase,  
    resolveSupportTicketUseCase    
);
        initialData.populate();


        ConsoleUtils.printHeader("Welcome to AcademiaDev!");


        var courseMenu = new CourseMenu(
            createCourseUseCase, 
            listCoursesUseCase, 
            searchCourseUseCase, 
            updateCourseUseCase, 
            inactivateCourseUseCase, 
            activateCourseUseCase
        );

        var userManagementMenu = new UserManagementMenu(
            listStudentsUseCase, 
            changeStudentPlanUseCase, 
            searchStudentUseCase, 
            registerAdminUseCase,
            listAdminsUseCase);

        var reportsMenu = new ReportsMenu(reportsUseCase);

        var registerMenu = new RegisterMenu(registerStudentUseCase);
        
        var SupportTicketMenu = new SupportTicketMenu(registerSupportTicketUseCase, listSupportTicketsUseCase, resolveSupportTicketUseCase);

        var adminMenu = new AdminMenu(courseMenu, userManagementMenu, reportsMenu, SupportTicketMenu);

        var studentMenu = new StudentMenu(enrollStudentUseCase, listCoursesUseCase, searchStudentUseCase, listEnrollmentsUseCase, updateEnrollProgressUseCase, SupportTicketMenu);

        var mainMenu = new MainMenu(adminMenu, registerMenu, studentMenu, searchStudentUseCase, searchAdminUseCase);



        mainMenu.show();
    }
}