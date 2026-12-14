package com.bootcamp.onlineschool.entity;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Exercise 1: age field with validation (16..100).
 */
class StudentAgeTest {

    private static final LocalDate ENROLLED = LocalDate.of(2023, 9, 1);

    private Student studentWithAge(int age) {
        return new Student("John Doe", "john.doe@school.edu", "STU001", ENROLLED, age);
    }

    @ParameterizedTest
    @ValueSource(ints = {16, 50, 100})
    void constructor_WithValidAge_ShouldStoreAge(int age) {
        assertEquals(age, studentWithAge(age).getAge());
    }

    @ParameterizedTest
    @ValueSource(ints = {15, 101, -5})
    void constructor_WithInvalidAge_ShouldThrow(int age) {
        assertThrows(IllegalArgumentException.class, () -> studentWithAge(age));
    }

    @ParameterizedTest
    @ValueSource(ints = {16, 50, 100})
    void setAge_WithValidAge_ShouldUpdateAge(int age) {
        Student student = studentWithAge(20);
        student.setAge(age);
        assertEquals(age, student.getAge());
    }

    @ParameterizedTest
    @ValueSource(ints = {15, 101, -5})
    void setAge_WithInvalidAge_ShouldThrowAndKeepOldValue(int age) {
        Student student = studentWithAge(20);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> student.setAge(age));

        assertTrue(ex.getMessage().contains("between 16 and 100"));
        assertEquals(20, student.getAge(), "A rejected age must not change the student");
    }

    @Test
    void setAge_WithNull_ShouldThrow() {
        Student student = studentWithAge(20);
        assertThrows(IllegalArgumentException.class, () -> student.setAge(null));
    }

    @Test
    void setAge_CanBeUpdatedSeveralTimes() {
        Student student = studentWithAge(20);
        student.setAge(21);
        student.setAge(35);
        assertEquals(35, student.getAge());
    }

    @Test
    void legacyConstructor_ShouldLeaveAgeEmpty() {
        Student student = new Student("John Doe", "john.doe@school.edu", "STU001", ENROLLED);
        assertNull(student.getAge());
    }

    @Test
    void isValidAge_ShouldCheckBoundaries() {
        assertTrue(Student.isValidAge(16));
        assertTrue(Student.isValidAge(100));
        assertFalse(Student.isValidAge(15));
        assertFalse(Student.isValidAge(101));
        assertFalse(Student.isValidAge(null));
    }

    @Test
    void toString_ShouldIncludeAge() {
        assertTrue(studentWithAge(23).toString().contains("age=23"));
    }
}
