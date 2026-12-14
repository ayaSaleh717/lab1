package com.bootcamp.onlineschool.service;

import com.bootcamp.onlineschool.dto.UserDTO;
import com.bootcamp.onlineschool.entity.Student;
import com.bootcamp.onlineschool.exception.ValidationException;
import com.bootcamp.onlineschool.repository.UserRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;

/**
 * Exercise 7: User is abstract, so a generic user can no longer be created through UserService,
 * and the DTO exposes the polymorphic role.
 */
class UserServiceCreateTest {

    @Test
    void create_ShouldExplainThatStudentOrTeacherMustBeUsed() {
        UserRepository repository = mock(UserRepository.class);
        UserService service = new UserService(repository);

        ValidationException ex = assertThrows(ValidationException.class,
                () -> service.create(new UserDTO("John Doe", "john.doe@school.edu")));

        assertTrue(ex.getMessage().contains("abstract"));
        verify(repository, never()).save(any());
    }

    @Test
    void findAll_ShouldExposeTheRoleOfEachUser() {
        UserRepository repository = mock(UserRepository.class);
        Student student = new Student("Sam", "sam@school.edu", "STU1", LocalDate.of(2023, 9, 1));
        when(repository.findAll()).thenReturn(List.of(student));

        List<String> roles = new UserService(repository).findAll().stream()
                .map(UserDTO::getRole).collect(Collectors.toList());

        assertEquals(List.of("Student"), roles);
    }
}
