package com.bootcamp.onlineschool.entity;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Exercise 2: student e-mails must end with "@school.edu" (and still contain "@" and ".").
 */
class StudentEmailValidationTest {

    @ParameterizedTest
    @ValueSource(strings = {"student@school.edu", "john.doe@school.edu", "JOHN@SCHOOL.EDU", " student@school.edu "})
    void isValidEmail_WithSchoolEmail_ShouldBeValid(String email) {
        assertTrue(Student.isValidEmail(email));
    }

    @ParameterizedTest
    @ValueSource(strings = {"student@gmail.com", "student@school.com", "invalid", "student@school.edu.fake",
            "student@other.school.edu", "@school.edu", "a@b@school.edu", "stu dent@school.edu"})
    void isValidEmail_WithWrongEmail_ShouldBeInvalid(String email) {
        assertFalse(Student.isValidEmail(email));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void isValidEmail_WithNullOrBlank_ShouldBeInvalid(String email) {
        assertFalse(Student.isValidEmail(email));
    }

    @Test
    void emailDomainConstant_ShouldBeSchoolEdu() {
        assertEquals("@school.edu", Student.EMAIL_DOMAIN);
    }
}
