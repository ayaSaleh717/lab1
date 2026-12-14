package com.bootcamp.onlineschool.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Exercise 7: Teacher.assignCourse / removeCourse / getCoursesTaught.
 */
class TeacherCoursesTest {

    private Teacher teacher;
    private Clazz fall;
    private Clazz spring;
    private Course java;
    private Course algebra;

    private static Course course(long id, String name) {
        Course c = new Course(name, "desc", 3, 10);
        c.setId(id);
        return c;
    }

    @BeforeEach
    void setUp() {
        teacher = new Teacher("Tina Teacher", "tina@school.edu", "EMP1", "Computer Science", LocalDate.of(2020, 8, 1));
        fall = new Clazz("CS Fall", "Fall", 2023, 30, teacher);
        spring = new Clazz("CS Spring", "Spring", 2024, 30, teacher);
        fall.setId(1L);
        spring.setId(2L);
        java = course(1, "Java");
        algebra = course(2, "algebra");
    }

    @Test
    void getCoursesTaught_NewTeacher_ShouldBeEmpty() {
        Teacher other = new Teacher("Other", "other@school.edu", "EMP2", "Art", LocalDate.of(2021, 1, 1));
        assertTrue(other.getCoursesTaught().isEmpty());
    }

    @Test
    void assignCourse_ShouldAddCourseToTheClassAndToCoursesTaught() {
        assertTrue(teacher.assignCourse(fall, java));

        assertEquals(List.of(java), teacher.getCoursesTaught());
        assertTrue(fall.getCourses().contains(java));
    }

    @Test
    void assignCourse_SameCourseTwiceInSameClass_ShouldReturnFalse() {
        assertTrue(teacher.assignCourse(fall, java));
        assertFalse(teacher.assignCourse(fall, java));
        assertEquals(1, teacher.getCoursesTaught().size());
    }

    @Test
    void assignCourse_ClassNotOwnedYet_ShouldAttachItToTheTeacher() {
        Clazz extra = new Clazz("Extra", "Fall", 2023, 10, null);
        extra.setId(3L);

        assertTrue(teacher.assignCourse(extra, java));

        assertTrue(teacher.getClasses().contains(extra));
        assertSame(teacher, extra.getTeacher());
    }

    @Test
    void assignCourse_NullArguments_ShouldThrow() {
        assertThrows(IllegalArgumentException.class, () -> teacher.assignCourse(null, java));
        assertThrows(IllegalArgumentException.class, () -> teacher.assignCourse(fall, null));
    }

    @Test
    void getCoursesTaught_SameCourseInTwoClasses_ShouldAppearOnce_AndBeSortedByName() {
        teacher.assignCourse(fall, java);
        teacher.assignCourse(spring, java);
        teacher.assignCourse(spring, algebra);

        assertEquals(List.of(algebra, java), teacher.getCoursesTaught());
    }

    @Test
    void removeCourse_ShouldRemoveItFromAllClasses() {
        teacher.assignCourse(fall, java);
        teacher.assignCourse(spring, java);
        teacher.assignCourse(spring, algebra);

        assertTrue(teacher.removeCourse(java));

        assertEquals(List.of(algebra), teacher.getCoursesTaught());
        assertFalse(fall.getCourses().contains(java));
        assertFalse(spring.getCourses().contains(java));
    }

    @Test
    void removeCourse_NotTaught_ShouldReturnFalse() {
        teacher.assignCourse(fall, java);

        assertFalse(teacher.removeCourse(algebra));
        assertEquals(1, teacher.getCoursesTaught().size());
    }

    @Test
    void removeCourse_Null_ShouldThrow() {
        assertThrows(IllegalArgumentException.class, () -> teacher.removeCourse(null));
    }
}
