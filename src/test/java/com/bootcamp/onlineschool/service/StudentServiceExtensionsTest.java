package com.bootcamp.onlineschool.service;

import com.bootcamp.onlineschool.dto.StudentDTO;
import com.bootcamp.onlineschool.entity.Course;
import com.bootcamp.onlineschool.entity.Registration;
import com.bootcamp.onlineschool.entity.Student;
import com.bootcamp.onlineschool.exception.ResourceNotFoundException;
import com.bootcamp.onlineschool.exception.ValidationException;
import com.bootcamp.onlineschool.repository.ClazzRepository;
import com.bootcamp.onlineschool.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Service-level tests for the homework features: e-mail domain and age validation (exercises 1-2),
 * e-mail search (3), filters (6), sorting (8), statistics (9) and GPA calculation (5).
 * The repositories are mocked with plain Mockito (no Spring context needed).
 */
class StudentServiceExtensionsTest {

    private StudentRepository studentRepository;
    private StudentService studentService;

    private static Student student(String name, String email, double gpa) {
        Student s = new Student(name, email, "ID-" + name.replace(' ', '-'), LocalDate.of(2023, 9, 1));
        s.setGpa(gpa);
        return s;
    }

    private static StudentDTO validDto() {
        return new StudentDTO("John Doe", "john.doe@school.edu", "STU001", LocalDate.of(2023, 1, 15));
    }

    private static List<String> names(List<StudentDTO> dtos) {
        return dtos.stream().map(StudentDTO::getName).collect(Collectors.toList());
    }

    @BeforeEach
    void setUp() {
        studentRepository = mock(StudentRepository.class);
        studentService = new StudentService(studentRepository, mock(ClazzRepository.class));
        when(studentRepository.save(any(Student.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    private void givenStudents(Student... students) {
        when(studentRepository.findAll()).thenReturn(List.of(students));
    }

    // ------------------------------------------------------------ exercises 1 and 2: validation

    @Test
    void create_WithValidSchoolEmailAndAge_ShouldSaveStudentWithAge() {
        StudentDTO dto = validDto();
        dto.setAge(20);

        StudentDTO result = studentService.create(dto);

        assertEquals(20, result.getAge());
        assertEquals("john.doe@school.edu", result.getEmail());
    }

    @Test
    void create_WithoutAge_ShouldStillWork() {
        StudentDTO result = studentService.create(validDto());

        assertNull(result.getAge());
    }

    @Test
    void create_WithNonSchoolEmail_ShouldThrowValidationException() {
        StudentDTO dto = validDto();
        dto.setEmail("student@gmail.com");

        ValidationException ex = assertThrows(ValidationException.class, () -> studentService.create(dto));

        assertTrue(ex.getMessage().contains("@school.edu"));
        verify(studentRepository, never()).save(any(Student.class));
    }

    @Test
    void create_WithInvalidAge_ShouldThrowValidationException() {
        for (int age : new int[]{15, 101, -5}) {
            StudentDTO dto = validDto();
            dto.setAge(age);

            ValidationException ex = assertThrows(ValidationException.class, () -> studentService.create(dto));

            assertTrue(ex.getMessage().contains("between 16 and 100"));
        }
    }

    @Test
    void create_WithBoundaryAges_ShouldWork() {
        for (int age : new int[]{16, 100}) {
            StudentDTO dto = validDto();
            dto.setAge(age);
            assertEquals(age, studentService.create(dto).getAge());
        }
    }

    @Test
    void create_WithGpaOutOfRange_ShouldThrowValidationException() {
        StudentDTO dto = validDto();
        dto.setGpa(4.5);

        assertThrows(ValidationException.class, () -> studentService.create(dto));
    }

    @Test
    void update_WithInvalidEmailDomain_ShouldThrowValidationException() {
        Student existing = student("John Doe", "john.doe@school.edu", 2.0);
        existing.setId(1L);
        when(studentRepository.findById(1L)).thenReturn(Optional.of(existing));
        StudentDTO dto = validDto();
        dto.setEmail("john.doe@school.com");

        assertThrows(ValidationException.class, () -> studentService.update(1L, dto));
    }

    @Test
    void update_WithAge_ShouldChangeTheAge() {
        Student existing = student("John Doe", "john.doe@school.edu", 2.0);
        existing.setId(1L);
        existing.setStudentId("STU001");
        when(studentRepository.findById(1L)).thenReturn(Optional.of(existing));
        StudentDTO dto = validDto();
        dto.setAge(33);

        StudentDTO result = studentService.update(1L, dto);

        assertEquals(33, result.getAge());
    }

    // ------------------------------------------------------------ exercise 3: find by e-mail

    @Test
    void findStudentByEmail_Existing_ShouldReturnDto() {
        Student john = student("John Doe", "john@school.edu", 3.0);
        when(studentRepository.findFirstByEmailIgnoreCase("JOHN@school.edu")).thenReturn(Optional.of(john));

        StudentDTO result = studentService.findStudentByEmail("JOHN@school.edu");

        assertNotNull(result);
        assertEquals("john@school.edu", result.getEmail());
    }

    @Test
    void findStudentByEmail_NotFound_ShouldReturnNull() {
        when(studentRepository.findFirstByEmailIgnoreCase("none@school.edu")).thenReturn(Optional.empty());

        assertNull(studentService.findStudentByEmail("none@school.edu"));
    }

    @Test
    void findStudentByEmail_NullOrBlank_ShouldReturnNullWithoutQuerying() {
        assertNull(studentService.findStudentByEmail(null));
        assertNull(studentService.findStudentByEmail(""));
        assertNull(studentService.findStudentByEmail("   "));
        verify(studentRepository, never()).findFirstByEmailIgnoreCase(any());
    }

    // ------------------------------------------------------------ exercise 6: filters

    @Test
    void findStudentsByGpaRange_ShouldFilterInclusively() {
        givenStudents(student("High", "h@school.edu", 3.8), student("Mid", "m@school.edu", 2.5),
                student("Low", "l@school.edu", 1.0));

        assertEquals(List.of("High", "Mid"), names(studentService.findStudentsByGpaRange(2.5, 4.0)));
    }

    @Test
    void findStudentsByGpaRange_MinGreaterThanMax_ShouldThrowValidationException() {
        givenStudents(student("High", "h@school.edu", 3.8));

        assertThrows(ValidationException.class, () -> studentService.findStudentsByGpaRange(3.0, 1.0));
    }

    @Test
    void findStudentsByEmailDomain_ShouldFilter_AndRejectBlankDomain() {
        givenStudents(student("In", "in@school.edu", 3.0), student("Out", "out@other.org", 3.0));

        assertEquals(List.of("In"), names(studentService.findStudentsByEmailDomain("School.EDU")));
        assertThrows(ValidationException.class, () -> studentService.findStudentsByEmailDomain(null));
    }

    // ------------------------------------------------------------ exercise 8: sorting

    @Test
    void getAllStudentsSorted_ByName_GpaAndDomain() {
        givenStudents(student("bob", "bob@b.org", 2.0), student("Alice", "alice@c.org", 3.0),
                student("Carl", "carl@a.org", 3.0));

        assertEquals(List.of("Alice", "bob", "Carl"), names(studentService.getAllStudentsSorted("name")));
        assertEquals(List.of("Alice", "Carl", "bob"), names(studentService.getAllStudentsSorted("gpa")));
        assertEquals(List.of("Carl", "bob", "Alice"), names(studentService.getAllStudentsSorted("domain")));
        assertEquals(List.of("Alice", "bob", "Carl"), names(studentService.getAllStudentsSorted((String) null)));
    }

    @Test
    void getAllStudentsSorted_UnknownOrder_ShouldThrowValidationException() {
        assertThrows(ValidationException.class, () -> studentService.getAllStudentsSorted("height"));
    }

    @Test
    void getAllStudentsSorted_WithComparator_ShouldUseIt() {
        givenStudents(student("B", "b@school.edu", 1.0), student("A", "a@school.edu", 2.0));

        List<StudentDTO> result = studentService.getAllStudentsSorted(
                java.util.Comparator.comparing(Student::getName));

        assertEquals(List.of("A", "B"), names(result));
        assertThrows(ValidationException.class, () -> studentService.getAllStudentsSorted((java.util.Comparator<Student>) null));
    }

    // ------------------------------------------------------------ exercise 9: statistics

    @Test
    void getGpaDistribution_ShouldCountStudentsPerLetter() {
        givenStudents(student("A1", "a1@school.edu", 3.9), student("B1", "b1@school.edu", 3.0),
                student("F1", "f1@school.edu", 0.2));

        Map<String, Integer> distribution = studentService.getGpaDistribution();

        assertEquals(1, distribution.get("A"));
        assertEquals(1, distribution.get("B"));
        assertEquals(0, distribution.get("C"));
        assertEquals(1, distribution.get("F"));
    }

    @Test
    void getTopStudents_ShouldReturnBestN_AndRejectNegative() {
        givenStudents(student("A", "a@school.edu", 2.0), student("B", "b@school.edu", 3.9),
                student("C", "c@school.edu", 3.0));

        assertEquals(List.of("B", "C"), names(studentService.getTopStudents(2)));
        assertTrue(studentService.getTopStudents(0).isEmpty());
        assertThrows(ValidationException.class, () -> studentService.getTopStudents(-1));
    }

    @Test
    void getStudentsByGpaPercentile_ShouldFilter_AndRejectInvalidPercentile() {
        givenStudents(student("A", "a@school.edu", 1.0), student("B", "b@school.edu", 2.0),
                student("C", "c@school.edu", 3.0), student("D", "d@school.edu", 4.0));

        assertEquals(List.of("D", "C"), names(studentService.getStudentsByGpaPercentile(50)));
        assertThrows(ValidationException.class, () -> studentService.getStudentsByGpaPercentile(101));
    }

    // ------------------------------------------------------------ exercise 5: GPA from registrations

    @Test
    void calculateGpa_ShouldUseGradedRegistrationsAndStoreTheResult() {
        Student john = student("John Doe", "john@school.edu", 0.0);
        john.setId(1L);
        Course java = new Course("Java", "d", 4, 10);
        java.setId(1L);
        Course math = new Course("Math", "d", 2, 10);
        math.setId(2L);
        Course art = new Course("Art", "d", 3, 10);
        art.setId(3L);
        Registration r1 = new Registration(LocalDate.now(), "COMPLETED", john, java);
        r1.setGrade("A");
        Registration r2 = new Registration(LocalDate.now(), "COMPLETED", john, math);
        r2.setGrade("C");
        Registration ungraded = new Registration(LocalDate.now(), "ACTIVE", john, art);
        john.getRegistrations().addAll(List.of(r1, r2, ungraded));
        when(studentRepository.findById(1L)).thenReturn(Optional.of(john));

        StudentDTO result = studentService.calculateGpa(1L);

        assertEquals(20.0 / 6.0, result.getGpa(), 1e-9);
        assertEquals(20.0 / 6.0, john.getGpa(), 1e-9);
        verify(studentRepository).save(john);
    }

    @Test
    void calculateGpa_UnknownStudent_ShouldThrowResourceNotFound() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> studentService.calculateGpa(99L));
    }
}
