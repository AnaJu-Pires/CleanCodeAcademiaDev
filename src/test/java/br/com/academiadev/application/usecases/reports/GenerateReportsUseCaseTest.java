package br.com.academiadev.application.usecases.reports;

import br.com.academiadev.application.usecases.courses.ListCoursesUseCase;
import br.com.academiadev.application.usecases.students.ListStudentsUseCase;
import br.com.academiadev.domain.entities.Course;
import br.com.academiadev.domain.entities.Enrollment;
import br.com.academiadev.domain.entities.Student;
import br.com.academiadev.domain.enums.DifficultyLevel;
import br.com.academiadev.domain.enums.SubscriptionPlan;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GenerateReportsUseCaseTest {

    @Mock
    private ListStudentsUseCase listStudentsUseCase;

    @Mock
    private ListCoursesUseCase listCoursesUseCase;

    @InjectMocks
    private GenerateReportsUseCase useCase;

    @Test
    void shouldReturnListOfStudentEmails() {
        Student s1 = new Student("Ana", "ana@test.com", SubscriptionPlan.BASIC);
        Student s2 = new Student("Bob", "bob@test.com", SubscriptionPlan.PREMIUM);
        when(listStudentsUseCase.execute()).thenReturn(Arrays.asList(s1, s2));

        List<String> result = useCase.getStudentEmails();

        assertEquals(2, result.size());
        assertTrue(result.contains("ana@test.com"));
        assertTrue(result.contains("bob@test.com"));
    }

    @Test
    void shouldReturnOnlyPremiumStudents() {
        Student s1 = new Student("Ana", "ana@test.com", SubscriptionPlan.BASIC);
        Student s2 = new Student("Bob", "bob@test.com", SubscriptionPlan.PREMIUM);
        when(listStudentsUseCase.execute()).thenReturn(Arrays.asList(s1, s2));

        List<Student> result = useCase.getPremiumStudents();

        assertEquals(1, result.size());
        assertEquals("Bob", result.get(0).getName());
    }

    @Test
    void shouldCalculateTotalCourseHours() {
        Course c1 = new Course("Java", "Desc", "Inst", 10, DifficultyLevel.BEGINNER);
        Course c2 = new Course("Advanced", "Desc", "Inst", 20, DifficultyLevel.ADVANCED);
        when(listCoursesUseCase.execute()).thenReturn(Arrays.asList(c1, c2));


        int total = useCase.getTotalCourseHours();

        assertEquals(30, total);
    }

    @Test
    void shouldFilterCoursesByDifficulty() {
        Course c1 = new Course("Java", "Desc", "Inst", 10, DifficultyLevel.BEGINNER);
        Course c2 = new Course("Python", "Desc", "Inst", 20, DifficultyLevel.BEGINNER);
        Course c3 = new Course("C++", "Desc", "Inst", 30, DifficultyLevel.ADVANCED);
        when(listCoursesUseCase.execute()).thenReturn(Arrays.asList(c1, c2, c3));

        List<Course> result = useCase.getCoursesByDifficulty(DifficultyLevel.BEGINNER);

        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(c -> c.getDifficultyLevel() == DifficultyLevel.BEGINNER));
    }

    @Test
    void shouldReturnUniqueInstructorsSorted() {
        Course c1 = new Course("A", "D", "Zack", 10, DifficultyLevel.BEGINNER);
        Course c2 = new Course("B", "D", "Alice", 10, DifficultyLevel.BEGINNER);
        Course c3 = new Course("C", "D", "Zack", 10, DifficultyLevel.BEGINNER); 
        when(listCoursesUseCase.execute()).thenReturn(Arrays.asList(c1, c2, c3));

        List<String> result = useCase.getUniqueInstructors();

        assertEquals(2, result.size());
        assertEquals("Alice", result.get(0)); 
        assertEquals("Zack", result.get(1));
    }

    @Test
    void shouldGroupStudentsByPlan() {
        Student s1 = new Student("A", "a@a.com", SubscriptionPlan.BASIC);
        Student s2 = new Student("B", "b@b.com", SubscriptionPlan.BASIC);
        Student s3 = new Student("C", "c@c.com", SubscriptionPlan.PREMIUM);
        when(listStudentsUseCase.execute()).thenReturn(Arrays.asList(s1, s2, s3));

        Map<SubscriptionPlan, List<Student>> result = useCase.groupStudentsByPlan();

        assertEquals(2, result.get(SubscriptionPlan.BASIC).size());
        assertEquals(1, result.get(SubscriptionPlan.PREMIUM).size());
    }

    @Test
    void shouldCalculateOverallProgress() {
        Course course = new Course("Java", "Desc", "Inst", 10, DifficultyLevel.BEGINNER); 
        
        Student s1 = new Student("A", "a@a.com", SubscriptionPlan.BASIC);
        s1.enroll(course);

        Enrollment e1 = s1.getEnrollments().get(0); 
        e1.addWatchedHours(5);

        Student s2 = new Student("B", "b@b.com", SubscriptionPlan.BASIC);
        s2.enroll(course);
        Enrollment e2 = s2.getEnrollments().get(0);
        e2.addWatchedHours(10); 

        when(listStudentsUseCase.execute()).thenReturn(Arrays.asList(s1, s2));

        double average = useCase.calculateOverallProgress();


        assertEquals(75.0, average);
    }

    @Test
    void shouldFindMostEngagedStudent() {

        Course c1 = new Course("Java", "Desc", "Inst", 100, DifficultyLevel.BEGINNER); 
        
        Student lazy = new Student("Lazy", "lazy@mail.com", SubscriptionPlan.BASIC);
        lazy.enroll(c1);
        lazy.getEnrollments().get(0).addWatchedHours(10); 

        Student nerd = new Student("Nerd", "nerd@mail.com", SubscriptionPlan.BASIC);
        nerd.enroll(c1);
        nerd.getEnrollments().get(0).addWatchedHours(50); 

        when(listStudentsUseCase.execute()).thenReturn(Arrays.asList(lazy, nerd));


        Student result = useCase.getMostEngagedStudent();


        assertNotNull(result);
        assertEquals("Nerd", result.getName());
    }


    @Test
    void shouldReturnAllCoursesForExport() {
        Course c1 = new Course("Java", "Desc", "Inst", 10, DifficultyLevel.BEGINNER);
        when(listCoursesUseCase.execute()).thenReturn(Collections.singletonList(c1));

        List<Course> result = useCase.getAllCourses();

        assertEquals(1, result.size());
    }

    @Test
    void shouldReturnAllStudentsForExport() {
        Student s1 = new Student("Ana", "ana@test.com", SubscriptionPlan.BASIC);
        when(listStudentsUseCase.execute()).thenReturn(Collections.singletonList(s1));

        List<Student> result = useCase.getAllStudents();

        assertEquals(1, result.size());
    }
}