package com.bootcamp.onlineschool.registry;

import com.bootcamp.onlineschool.entity.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Exercise 3 (find by e-mail) and Exercise 6 (GPA range / e-mail domain filters with streams).
 */
class StudentRegistrySearchTest {

    private StudentRegistry registry;
    private Student john;
    private Student jane;
    private Student mike;

    static Student student(String name, String email, double gpa) {
        Student s = new Student(name, email, "ID-" + name.replace(' ', '-'), LocalDate.of(2023, 9, 1));
        s.setGpa(gpa);
        return s;
    }

    @BeforeEach
    void setUp() {
        john = student("John Doe", "john@school.edu", 3.8);
        jane = student("Jane Roe", "jane@school.edu", 2.5);
        mike = student("Mike Poe", "mike@other.org", 1.0);
        registry = new StudentRegistry(List.of(john, jane, mike));
    }

    // ------------------------------------------------------------ Exercise 3

    @Test
    void findStudentByEmail_ExactMatch_ShouldReturnStudent() {
        assertSame(john, registry.findStudentByEmail("john@school.edu"));
    }

    @Test
    void findStudentByEmail_DifferentCase_ShouldReturnStudent() {
        assertSame(john, registry.findStudentByEmail("JOHN@school.edu"));
        assertSame(john, registry.findStudentByEmail("John@SCHOOL.EDU"));
    }

    @Test
    void findStudentByEmail_SurroundingSpaces_ShouldBeIgnored() {
        assertSame(jane, registry.findStudentByEmail("  jane@school.edu "));
    }

    @Test
    void findStudentByEmail_NonExistent_ShouldReturnNull() {
        assertNull(registry.findStudentByEmail("nobody@school.edu"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void findStudentByEmail_NullOrEmpty_ShouldReturnNull(String email) {
        assertNull(registry.findStudentByEmail(email));
    }

    @Test
    void findStudentByEmail_EmptyRegistry_ShouldReturnNull() {
        assertNull(new StudentRegistry().findStudentByEmail("john@school.edu"));
    }

    @Test
    void findStudentByEmail_StudentWithNullEmail_ShouldNotBreakSearch() {
        Student noEmail = student("No Email", "x@school.edu", 1.0);
        noEmail.setEmail(null);
        StudentRegistry r = new StudentRegistry(List.of(noEmail, john));

        assertSame(john, r.findStudentByEmail("john@school.edu"));
    }

    // ------------------------------------------------------------ Exercise 6: GPA range

    @Test
    void findStudentsByGpaRange_ShouldIncludeBothBoundaries() {
        List<Student> result = registry.findStudentsByGpaRange(2.5, 3.8);

        assertEquals(List.of(john, jane), result);
    }

    @Test
    void findStudentsByGpaRange_NoMatches_ShouldReturnEmptyList() {
        assertTrue(registry.findStudentsByGpaRange(3.9, 4.0).isEmpty());
    }

    @Test
    void findStudentsByGpaRange_AllMatch_ShouldReturnEveryone() {
        assertEquals(3, registry.findStudentsByGpaRange(0.0, 4.0).size());
    }

    @Test
    void findStudentsByGpaRange_MinEqualsMax_ShouldReturnExactMatches() {
        assertEquals(List.of(mike), registry.findStudentsByGpaRange(1.0, 1.0));
    }

    @Test
    void findStudentsByGpaRange_MinGreaterThanMax_ShouldThrow() {
        assertThrows(IllegalArgumentException.class, () -> registry.findStudentsByGpaRange(3.0, 2.0));
    }

    @Test
    void findStudentsByGpaRange_NaN_ShouldThrow() {
        assertThrows(IllegalArgumentException.class, () -> registry.findStudentsByGpaRange(Double.NaN, 2.0));
    }

    @Test
    void findStudentsByGpaRange_EmptyRegistry_ShouldReturnEmptyList() {
        assertTrue(new StudentRegistry().findStudentsByGpaRange(0.0, 4.0).isEmpty());
    }

    // ------------------------------------------------------------ Exercise 6: e-mail domain

    @Test
    void findStudentsByEmailDomain_ExactMatch_ShouldReturnMatchingStudents() {
        assertEquals(List.of(john, jane), registry.findStudentsByEmailDomain("school.edu"));
        assertEquals(List.of(mike), registry.findStudentsByEmailDomain("other.org"));
    }

    @Test
    void findStudentsByEmailDomain_WithLeadingAt_ShouldWork() {
        assertEquals(List.of(john, jane), registry.findStudentsByEmailDomain("@school.edu"));
    }

    @Test
    void findStudentsByEmailDomain_ShouldIgnoreCase() {
        assertEquals(List.of(john, jane), registry.findStudentsByEmailDomain("SCHOOL.EDU"));
        Student upper = student("Upper Case", "UP@SCHOOL.EDU", 3.0);
        assertEquals(1, new StudentRegistry(List.of(upper)).findStudentsByEmailDomain("school.edu").size());
    }

    @Test
    void findStudentsByEmailDomain_PartialDomain_ShouldNotMatch() {
        assertTrue(registry.findStudentsByEmailDomain("school").isEmpty());
        assertTrue(registry.findStudentsByEmailDomain("edu").isEmpty());
    }

    @Test
    void findStudentsByEmailDomain_UnknownDomain_ShouldReturnEmptyList() {
        assertTrue(registry.findStudentsByEmailDomain("unknown.com").isEmpty());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"  "})
    void findStudentsByEmailDomain_NullOrBlank_ShouldThrow(String domain) {
        assertThrows(IllegalArgumentException.class, () -> registry.findStudentsByEmailDomain(domain));
    }

    @Test
    void findStudentsByEmailDomain_EmptyRegistry_ShouldReturnEmptyList() {
        assertTrue(new StudentRegistry().findStudentsByEmailDomain("school.edu").isEmpty());
    }

    // ------------------------------------------------------------ registry basics

    @Test
    void addStudent_ShouldAddAndRejectNull() {
        StudentRegistry r = new StudentRegistry();
        r.addStudent(john);

        assertEquals(1, r.size());
        assertFalse(r.isEmpty());
        assertThrows(IllegalArgumentException.class, () -> r.addStudent(null));
    }

    @Test
    void constructor_ShouldIgnoreNullElementsAndNullCollection() {
        assertEquals(1, new StudentRegistry(java.util.Arrays.asList(john, null)).size());
        assertTrue(new StudentRegistry((List<Student>) null).isEmpty());
    }

    @Test
    void getAllStudents_ShouldBeUnmodifiable() {
        assertThrows(UnsupportedOperationException.class, () -> registry.getAllStudents().clear());
    }
}
