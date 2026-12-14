package com.bootcamp.onlineschool.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Exercise 4: course enrollment (Student <-> Course through Registration).
 */
class StudentEnrollmentTest {

    private Student student;
    private Course java;
    private Course math;

    private static Course course(Long id, String name, int credits) {
        Course c = new Course(name, "desc", credits, 10);
        c.setId(id);
        return c;
    }

    @BeforeEach
    void setUp() {
        student = new Student("John Doe", "john.doe@school.edu", "STU001", LocalDate.of(2023, 9, 1));
        java = course(1L, "Java", 4);
        math = course(2L, "Calculus", 3);
    }

    // ---- Course class (equals / hashCode / toString)

    @Test
    void course_EqualsAndHashCode_ShouldUseId() {
        Course same = course(1L, "Another name", 9);
        assertEquals(java, same);
        assertEquals(java.hashCode(), same.hashCode());
        assertNotEquals(java, math);
        assertNotEquals(java, null);
        assertNotEquals(java, "Java");
    }

    @Test
    void course_WithoutId_ShouldOnlyEqualItself() {
        Course a = new Course("A", "d", 1, 1);
        Course b = new Course("A", "d", 1, 1);
        assertEquals(a, a);
        assertNotEquals(a, b);
    }

    @Test
    void course_ToString_ShouldContainName() {
        assertTrue(java.toString().contains("Java"));
    }

    // ---- enrollInCourse

    @Test
    void enrollInCourse_ShouldAddCourse() {
        assertTrue(student.enrollInCourse(java));

        assertEquals(List.of(java), student.getEnrolledCourses());
    }

    @Test
    void enrollInCourse_ShouldCreateActiveRegistrationLinkedToBothSides() {
        student.enrollInCourse(java);

        Registration registration = student.getRegistrations().iterator().next();
        assertEquals(Registration.STATUS_ACTIVE, registration.getStatus());
        assertSame(student, registration.getStudent());
        assertSame(java, registration.getCourse());
        assertTrue(java.getRegistrations().contains(registration));
    }

    @Test
    void enrollInCourse_Duplicate_ShouldBePrevented() {
        assertTrue(student.enrollInCourse(java));
        assertFalse(student.enrollInCourse(java));
        assertFalse(student.enrollInCourse(course(1L, "Java copy with same id", 4)));

        assertEquals(1, student.getEnrolledCourses().size());
        assertEquals(1, student.getRegistrations().size());
    }

    @Test
    void enrollInCourse_WithNull_ShouldThrow() {
        assertThrows(IllegalArgumentException.class, () -> student.enrollInCourse(null));
    }

    @Test
    void enrollInCourse_AfterDrop_ShouldReactivateTheSameRegistration() {
        student.enrollInCourse(java);
        student.dropCourse(1L);

        assertTrue(student.enrollInCourse(java));

        assertEquals(List.of(java), student.getEnrolledCourses());
        assertEquals(1, student.getRegistrations().size());
    }

    // ---- dropCourse

    @Test
    void dropCourse_ShouldRemoveCourseFromEnrolledCourses() {
        student.enrollInCourse(java);
        student.enrollInCourse(math);

        assertTrue(student.dropCourse(1L));

        assertEquals(List.of(math), student.getEnrolledCourses());
    }

    @Test
    void dropCourse_ShouldKeepTheRegistrationWithDroppedStatus() {
        student.enrollInCourse(java);
        student.dropCourse(1L);

        Registration registration = student.getRegistrations().iterator().next();
        assertEquals(Registration.STATUS_DROPPED, registration.getStatus());
    }

    @Test
    void dropCourse_NonExistentCourse_ShouldReturnFalse() {
        student.enrollInCourse(java);

        assertFalse(student.dropCourse(99L));

        assertEquals(1, student.getEnrolledCourses().size());
    }

    @Test
    void dropCourse_AlreadyDropped_ShouldReturnFalse() {
        student.enrollInCourse(java);
        assertTrue(student.dropCourse(1L));
        assertFalse(student.dropCourse(1L));
    }

    @Test
    void dropCourse_WithNullId_ShouldThrow() {
        assertThrows(IllegalArgumentException.class, () -> student.dropCourse(null));
    }

    // ---- getEnrolledCourses / getTotalCredits

    @Test
    void getEnrolledCourses_WhenNothingEnrolled_ShouldBeEmpty() {
        assertTrue(student.getEnrolledCourses().isEmpty());
    }

    @Test
    void getEnrolledCourses_ShouldBeSortedByName() {
        student.enrollInCourse(java);
        student.enrollInCourse(math);

        assertEquals(List.of(math, java), student.getEnrolledCourses());
    }

    @Test
    void getEnrolledCourses_ShouldReturnACopy() {
        student.enrollInCourse(java);

        student.getEnrolledCourses().clear();

        assertEquals(1, student.getEnrolledCourses().size());
    }

    @Test
    void getTotalCredits_ShouldSumCreditsOfEnrolledCourses() {
        student.enrollInCourse(java);
        student.enrollInCourse(math);

        assertEquals(7, student.getTotalCredits());
    }

    @Test
    void getTotalCredits_ShouldIgnoreDroppedCourses() {
        student.enrollInCourse(java);
        student.enrollInCourse(math);
        student.dropCourse(1L);

        assertEquals(3, student.getTotalCredits());
    }

    @Test
    void getTotalCredits_WhenNothingEnrolled_ShouldBeZero() {
        assertEquals(0, student.getTotalCredits());
    }

    @Test
    void getTotalCredits_ShouldTreatMissingCreditsAsZero() {
        Course noCredits = course(3L, "Seminar", 1);
        noCredits.setCredits(null);
        student.enrollInCourse(noCredits);
        student.enrollInCourse(java);

        assertEquals(4, student.getTotalCredits());
    }
}
