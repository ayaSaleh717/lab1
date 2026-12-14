package com.bootcamp.onlineschool.comparator;

import com.bootcamp.onlineschool.entity.Student;
import com.bootcamp.onlineschool.registry.StudentRegistry;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Exercise 8: custom comparators and StudentRegistry.getAllStudentsSorted.
 */
class StudentComparatorsTest {

    private static Student student(String name, String email, double gpa) {
        Student s = new Student(name, email, "ID-" + name, LocalDate.of(2023, 9, 1));
        s.setGpa(gpa);
        return s;
    }

    private static List<String> names(List<Student> students) {
        return students.stream().map(Student::getName).collect(Collectors.toList());
    }

    // ------------------------------------------------------------ StudentNameComparator

    @Test
    void nameComparator_ShouldSortIgnoringCase() {
        List<Student> students = new ArrayList<>(List.of(
                student("bob", "b@school.edu", 1),
                student("Alice", "a@school.edu", 1),
                student("carol", "c@school.edu", 1),
                student("ALAN", "al@school.edu", 1)));

        students.sort(new StudentNameComparator());

        assertEquals(List.of("ALAN", "Alice", "bob", "carol"), names(students));
    }

    @Test
    void nameComparator_EqualNamesDifferentCase_ShouldBeEqual() {
        assertEquals(0, new StudentNameComparator().compare(
                student("alice", "a@school.edu", 1), student("ALICE", "b@school.edu", 1)));
    }

    @Test
    void nameComparator_NullStudentsAndNames_ShouldComeLastWithoutThrowing() {
        Student noName = student("x", "n@school.edu", 1);
        noName.setName(null);
        List<Student> students = new ArrayList<>(Arrays.asList(noName, null, student("Zed", "z@school.edu", 1),
                student("Amy", "a@school.edu", 1)));

        students.sort(new StudentNameComparator());

        assertEquals("Amy", students.get(0).getName());
        assertEquals("Zed", students.get(1).getName());
        assertSame(noName, students.get(2));
        assertNull(students.get(3));
    }

    // ------------------------------------------------------------ StudentGpaNameComparator

    @Test
    void gpaNameComparator_ShouldSortByGpaDescending() {
        List<Student> students = new ArrayList<>(List.of(
                student("A", "a@school.edu", 2.0),
                student("B", "b@school.edu", 4.0),
                student("C", "c@school.edu", 3.0)));

        students.sort(new StudentGpaNameComparator());

        assertEquals(List.of("B", "C", "A"), names(students));
    }

    @Test
    void gpaNameComparator_TieOnGpa_ShouldSortByNameAscending() {
        List<Student> students = new ArrayList<>(List.of(
                student("Zoe", "z@school.edu", 3.5),
                student("adam", "a@school.edu", 3.5),
                student("Mia", "m@school.edu", 3.5),
                student("Top", "t@school.edu", 4.0)));

        students.sort(new StudentGpaNameComparator());

        assertEquals(List.of("Top", "adam", "Mia", "Zoe"), names(students));
    }

    @Test
    void gpaNameComparator_NullStudent_ShouldBeLast() {
        List<Student> students = new ArrayList<>(Arrays.asList(null, student("A", "a@school.edu", 1.0)));

        students.sort(new StudentGpaNameComparator());

        assertEquals("A", students.get(0).getName());
        assertNull(students.get(1));
    }

    // ------------------------------------------------------------ StudentEmailDomainComparator

    @Test
    void emailDomainComparator_ShouldSortByDomainThenName() {
        List<Student> students = new ArrayList<>(List.of(
                student("Zoe", "zoe@b.org", 1),
                student("Bob", "bob@a.com", 1),
                student("Amy", "amy@b.org", 1),
                student("Cat", "cat@A.COM", 1)));

        students.sort(new StudentEmailDomainComparator());

        // a.com: Bob, Cat   then   b.org: Amy, Zoe
        assertEquals(List.of("Bob", "Cat", "Amy", "Zoe"), names(students));
    }

    @Test
    void emailDomainComparator_MissingOrInvalidEmail_ShouldBeLast() {
        Student noEmail = student("Nobody", "x@a.com", 1);
        noEmail.setEmail(null);
        Student invalid = student("Invalid", "x@a.com", 1);
        invalid.setEmail("not-an-email");
        List<Student> students = new ArrayList<>(Arrays.asList(noEmail, invalid, student("Ann", "ann@a.com", 1)));

        students.sort(new StudentEmailDomainComparator());

        assertEquals("Ann", students.get(0).getName());
        assertEquals(List.of("Invalid", "Nobody"), names(students.subList(1, 3)));
    }

    // ------------------------------------------------------------ edge cases and registry integration

    @Test
    void comparators_EmptyAndSingleElementLists_ShouldWork() {
        List<Student> empty = new ArrayList<>();
        List<Student> single = new ArrayList<>(List.of(student("Solo", "s@school.edu", 2.0)));

        for (java.util.Comparator<Student> comparator : List.<java.util.Comparator<Student>>of(
                new StudentNameComparator(), new StudentGpaNameComparator(), new StudentEmailDomainComparator())) {
            Collections.sort(empty, comparator);
            Collections.sort(single, comparator);
        }

        assertTrue(empty.isEmpty());
        assertEquals(1, single.size());
    }

    @Test
    void registry_GetAllStudentsSorted_ShouldSortWithComparatorWithoutChangingRegistry() {
        Student b = student("Bob", "b@school.edu", 2.0);
        Student a = student("Alice", "a@school.edu", 3.0);
        StudentRegistry registry = new StudentRegistry(List.of(b, a));

        assertEquals(List.of(a, b), registry.getAllStudentsSorted(new StudentNameComparator()));
        assertEquals(List.of(a, b), registry.getAllStudentsSorted(new StudentGpaNameComparator()));
        assertEquals(List.of(b, a), registry.getAllStudents(), "The registry order must not change");
    }

    @Test
    void registry_GetAllStudentsSorted_WithNullComparator_ShouldThrow() {
        assertThrows(IllegalArgumentException.class, () -> new StudentRegistry().getAllStudentsSorted(null));
    }

    @Test
    void registry_GetAllStudentsSorted_EmptyRegistry_ShouldReturnEmptyList() {
        assertTrue(new StudentRegistry().getAllStudentsSorted(new StudentNameComparator()).isEmpty());
    }

    @Test
    void registry_GetAllStudentsSorted_CustomLambdaComparator_ShouldWork() {
        Student young = student("Young", "y@school.edu", 1);
        young.setAge(18);
        Student old = student("Old", "o@school.edu", 1);
        old.setAge(60);
        StudentRegistry registry = new StudentRegistry(List.of(old, young));

        List<Student> sorted = registry.getAllStudentsSorted(java.util.Comparator.comparing(Student::getAge));

        assertEquals(List.of(young, old), sorted);
    }
}
