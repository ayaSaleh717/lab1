package com.bootcamp.onlineschool.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Exercise 5: credit-weighted GPA calculation (A=4.0, B=3.0, C=2.0, D=1.0, F=0.0).
 */
class StudentGpaTest {

    private static final double DELTA = 1e-9;

    private Student student;

    private static Course course(long id, int credits) {
        Course c = new Course("Course " + id, "desc", credits, 10);
        c.setId(id);
        return c;
    }

    @BeforeEach
    void setUp() {
        student = new Student("John Doe", "john.doe@school.edu", "STU001", LocalDate.of(2023, 9, 1));
    }

    @Test
    void calculateGpa_AllAs_ShouldBePerfect() {
        Map<Course, String> grades = new LinkedHashMap<>();
        grades.put(course(1, 3), "A");
        grades.put(course(2, 4), "A");
        grades.put(course(3, 2), "A");

        assertEquals(4.0, student.calculateGpa(grades), DELTA);
        assertEquals(4.0, student.getGpa(), DELTA, "The GPA field must be updated automatically");
    }

    @Test
    void calculateGpa_MixedGrades_ShouldBeWeightedByCredits() {
        Map<Course, String> grades = new LinkedHashMap<>();
        grades.put(course(1, 3), "A"); // 12
        grades.put(course(2, 3), "B"); // 9
        grades.put(course(3, 3), "C"); // 6
        grades.put(course(4, 3), "D"); // 3
        grades.put(course(5, 3), "F"); // 0

        assertEquals(2.0, student.calculateGpa(grades), DELTA);
    }

    @Test
    void calculateGpa_DifferentCredits_ShouldWeightHeavyCoursesMore() {
        Map<Course, String> grades = new LinkedHashMap<>();
        grades.put(course(1, 4), "A"); // 16 points
        grades.put(course(2, 2), "C"); // 4 points

        // (16 + 4) / 6
        assertEquals(20.0 / 6.0, student.calculateGpa(grades), DELTA);
    }

    @Test
    void calculateGpa_InvalidGrades_ShouldBeIgnored() {
        Map<Course, String> grades = new LinkedHashMap<>();
        grades.put(course(1, 3), "A");
        grades.put(course(2, 3), "Z");
        grades.put(course(3, 3), "");
        grades.put(course(4, 3), null);
        grades.put(course(5, 3), "A+");

        assertEquals(4.0, student.calculateGpa(grades), DELTA);
    }

    @Test
    void calculateGpa_OnlyInvalidGrades_ShouldBeZero() {
        Map<Course, String> grades = new HashMap<>();
        grades.put(course(1, 3), "X");

        assertEquals(0.0, student.calculateGpa(grades), DELTA);
    }

    @Test
    void calculateGpa_LowercaseAndSpacedGrades_ShouldBeAccepted() {
        Map<Course, String> grades = new LinkedHashMap<>();
        grades.put(course(1, 3), " a ");
        grades.put(course(2, 3), "b");

        assertEquals(3.5, student.calculateGpa(grades), DELTA);
    }

    @Test
    void calculateGpa_EmptyMap_ShouldBeZero() {
        student.setGpa(3.0);

        assertEquals(0.0, student.calculateGpa(new HashMap<>()), DELTA);
        assertEquals(0.0, student.getGpa(), DELTA);
    }

    @Test
    void calculateGpa_NullMap_ShouldBeZero() {
        assertEquals(0.0, student.calculateGpa(null), DELTA);
    }

    @Test
    void calculateGpa_CoursesWithoutCredits_ShouldBeIgnored() {
        Course noCredits = course(1, 3);
        noCredits.setCredits(null);
        Course zeroCredits = course(2, 0);
        Map<Course, String> grades = new LinkedHashMap<>();
        grades.put(noCredits, "F");
        grades.put(zeroCredits, "F");
        grades.put(course(3, 3), "B");

        assertEquals(3.0, student.calculateGpa(grades), DELTA);
    }

    @Test
    void calculateGpa_ShouldOverwritePreviousGpa() {
        student.setGpa(1.0);
        Map<Course, String> grades = new HashMap<>();
        grades.put(course(1, 3), "B");

        student.calculateGpa(grades);

        assertEquals(3.0, student.getGpa(), DELTA);
    }

    @Test
    void getGpa_WhenNeverCalculated_ShouldBeZero() {
        assertEquals(0.0, student.getGpa(), DELTA);
    }

    @Test
    void setGpa_OutOfRange_ShouldThrow() {
        assertThrows(IllegalArgumentException.class, () -> student.setGpa(-0.1));
        assertThrows(IllegalArgumentException.class, () -> student.setGpa(4.1));
        assertThrows(IllegalArgumentException.class, () -> student.setGpa(Double.NaN));
    }
}
