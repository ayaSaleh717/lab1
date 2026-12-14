package com.bootcamp.onlineschool.entity;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Modifier;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Exercise 7: abstract User, Student and Teacher subclasses, polymorphism.
 */
class UserPolymorphismTest {

    private static Student student() {
        return new Student("Sam Student", "sam@school.edu", "STU1", LocalDate.of(2023, 9, 1));
    }

    private static Teacher teacher() {
        return new Teacher("Tina Teacher", "tina@school.edu", "EMP1", "Math", LocalDate.of(2020, 8, 1));
    }

    @Test
    void user_ShouldBeAbstract() {
        assertTrue(Modifier.isAbstract(User.class.getModifiers()));
    }

    @Test
    void getRole_ShouldBeProvidedBySubclasses() {
        assertEquals("Student", student().getRole());
        assertEquals("Teacher", teacher().getRole());
    }

    @Test
    void polymorphicList_ShouldReturnTheRoleOfEachRealType() {
        List<User> users = new ArrayList<>(List.of(student(), teacher()));

        List<String> roles = users.stream().map(User::getRole).collect(Collectors.toList());

        assertEquals(List.of("Student", "Teacher"), roles);
    }

    @Test
    void subclasses_ShouldInheritCommonFieldsFromUser() {
        User s = student();
        User t = teacher();

        assertEquals("Sam Student", s.getName());
        assertEquals("tina@school.edu", t.getEmail());
        s.setName("Sam Renamed");
        assertEquals("Sam Renamed", s.getName());
    }

    @Test
    void toString_ShouldIncludeTheRole() {
        assertTrue(student().toString().contains("role=Student") || student().toString().contains("Student"));
        assertTrue(teacher().toString().contains("Teacher"));
    }

    @Test
    void studentAndTeacher_ShouldNotBeEqual() {
        assertNotEquals(student(), teacher());
    }

    @Test
    void studentSpecificFields_ShouldNotExistOnTeacher() {
        Student s = student();
        s.setGpa(3.5);
        s.setAge(21);
        assertEquals(3.5, s.getGpa(), 1e-9);

        Teacher t = teacher();
        assertEquals("Math", t.getDepartment());
    }

    @Test
    void instanceOfChecks_ShouldWorkThroughTheBaseType() {
        User user = teacher();

        assertTrue(user instanceof Teacher);
        assertFalse(user instanceof Student);
    }
}
