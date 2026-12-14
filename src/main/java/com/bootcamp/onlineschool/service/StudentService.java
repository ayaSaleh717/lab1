package com.bootcamp.onlineschool.service;

import com.bootcamp.onlineschool.comparator.StudentEmailDomainComparator;
import com.bootcamp.onlineschool.comparator.StudentGpaNameComparator;
import com.bootcamp.onlineschool.comparator.StudentNameComparator;
import com.bootcamp.onlineschool.dto.StudentDTO;
import com.bootcamp.onlineschool.entity.Course;
import com.bootcamp.onlineschool.entity.Registration;
import com.bootcamp.onlineschool.entity.Student;
import com.bootcamp.onlineschool.entity.Clazz;
import com.bootcamp.onlineschool.exception.ResourceNotFoundException;
import com.bootcamp.onlineschool.exception.ValidationException;
import com.bootcamp.onlineschool.repository.StudentRepository;
import com.bootcamp.onlineschool.registry.StudentRegistry;
import com.bootcamp.onlineschool.repository.ClazzRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * Service class for managing Student entities
 * Provides CRUD operations, relationship management, and business logic validation
 */
@Service
@Transactional
public class StudentService {

    private final StudentRepository studentRepository;
    private final ClazzRepository clazzRepository;

    @Autowired
    public StudentService(StudentRepository studentRepository, ClazzRepository clazzRepository) {
        this.studentRepository = studentRepository;
        this.clazzRepository = clazzRepository;
    }

    /**
     * Create a new student
     * @param studentDTO the student data
     * @return the created student
     * @throws ValidationException if validation fails
     */
    public StudentDTO create(StudentDTO studentDTO) {
        validateStudentForCreation(studentDTO);
        
        Student student = studentDTO.toEntity();
        Student savedStudent = studentRepository.save(student);
        return StudentDTO.fromEntity(savedStudent);
    }

    /**
     * Retrieve all students
     * @return List of all students as DTOs
     */
    @Transactional(readOnly = true)
    public List<StudentDTO> findAll() {
        return studentRepository.findAll().stream()
                .map(StudentDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Find student by ID
     * @param id the student ID
     * @return the student DTO if found
     * @throws ResourceNotFoundException if student not found
     */
    @Transactional(readOnly = true)
    public StudentDTO findById(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student", "id", id));
        return StudentDTO.fromEntity(student);
    }

    /**
     * Find student by student ID
     * @param studentId the student ID
     * @return Optional containing the student DTO if found
     */
    @Transactional(readOnly = true)
    public Optional<StudentDTO> findByStudentId(String studentId) {
        validateStudentId(studentId);
        return studentRepository.findByStudentId(studentId)
                .map(StudentDTO::fromEntity);
    }

    /**
     * Find student by email
     * @param email the email address
     * @return Optional containing the student DTO if found
     */
    @Transactional(readOnly = true)
    public Optional<StudentDTO> findByEmail(String email) {
        validateEmail(email);
        return studentRepository.findByEmail(email)
                .map(StudentDTO::fromEntity);
    }

    /**
     * Find students by class ID
     * @param clazzId the class ID
     * @return List of students enrolled in the class
     */
    @Transactional(readOnly = true)
    public List<StudentDTO> findStudentsByClazzId(Long clazzId) {
        if (clazzId == null) {
            throw new ValidationException("Class ID cannot be null");
        }
        return studentRepository.findStudentsByClazzId(clazzId).stream()
                .map(StudentDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Update an existing student
     * @param id the student ID
     * @param studentDTO the updated student data
     * @return the updated student DTO
     * @throws ResourceNotFoundException if student not found
     * @throws ValidationException if validation fails
     */
    public StudentDTO update(Long id, StudentDTO studentDTO) {
        Student existingStudent = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student", "id", id));
        
        validateStudentForUpdate(studentDTO, existingStudent);
        
        // Update fields
        existingStudent.setName(studentDTO.getName());
        existingStudent.setEmail(studentDTO.getEmail());
        existingStudent.setStudentId(studentDTO.getStudentId());
        existingStudent.setEnrollmentDate(studentDTO.getEnrollmentDate());
        if (studentDTO.getAge() != null) {
            existingStudent.setAge(studentDTO.getAge());
        }
        if (studentDTO.getGpa() != null) {
            existingStudent.setGpa(studentDTO.getGpa());
        }
        
        Student savedStudent = studentRepository.save(existingStudent);
        return StudentDTO.fromEntity(savedStudent);
    }

    /**
     * Delete student by ID
     * @param id the student ID
     * @throws ResourceNotFoundException if student not found
     */
    public void deleteById(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student", "id", id));
        studentRepository.delete(student);
    }

    /**
     * Enroll student in a class
     * @param studentId the student ID
     * @param clazzId the class ID
     * @return the updated student DTO
     * @throws ResourceNotFoundException if student or class not found
     * @throws ValidationException if enrollment validation fails
     */
    public StudentDTO enrollInClass(Long studentId, Long clazzId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", "id", studentId));
        
        Clazz clazz = clazzRepository.findById(clazzId)
                .orElseThrow(() -> new ResourceNotFoundException("Class", "id", clazzId));
        
        validateClassEnrollment(student, clazz);
        
        student.addClazz(clazz);
        Student savedStudent = studentRepository.save(student);
        return StudentDTO.fromEntity(savedStudent);
    }

    /**
     * Remove student from a class
     * @param studentId the student ID
     * @param clazzId the class ID
     * @return the updated student DTO
     * @throws ResourceNotFoundException if student or class not found
     */
    public StudentDTO removeFromClass(Long studentId, Long clazzId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", "id", studentId));
        
        Clazz clazz = clazzRepository.findById(clazzId)
                .orElseThrow(() -> new ResourceNotFoundException("Class", "id", clazzId));
        
        student.removeClazz(clazz);
        Student savedStudent = studentRepository.save(student);
        return StudentDTO.fromEntity(savedStudent);
    }

    /**
     * Check if student exists by student ID
     * @param studentId the student ID
     * @return true if student exists, false otherwise
     */
    @Transactional(readOnly = true)
    public boolean existsByStudentId(String studentId) {
        validateStudentId(studentId);
        return studentRepository.existsByStudentId(studentId);
    }

    // ------------------------------------------------------------------ Search, sorting and statistics
    // (the in-memory analysis is done by StudentRegistry, which uses the Streams API)

    /**
     * Find a student by e-mail ignoring case.
     * @param email the email address (may be null or blank)
     * @return the student DTO, or null if the e-mail is null/blank or no student has it
     */
    @Transactional(readOnly = true)
    public StudentDTO findStudentByEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return null;
        }
        return studentRepository.findFirstByEmailIgnoreCase(email.trim())
                .map(StudentDTO::fromEntity)
                .orElse(null);
    }

    /**
     * Find students whose GPA is between min and max (both inclusive)
     * @throws ValidationException if min is greater than max
     */
    @Transactional(readOnly = true)
    public List<StudentDTO> findStudentsByGpaRange(double min, double max) {
        return toDtos(() -> registry().findStudentsByGpaRange(min, max));
    }

    /**
     * Find students with the given e-mail domain (case-insensitive, with or without leading '@')
     * @throws ValidationException if the domain is null or blank
     */
    @Transactional(readOnly = true)
    public List<StudentDTO> findStudentsByEmailDomain(String domain) {
        return toDtos(() -> registry().findStudentsByEmailDomain(domain));
    }

    /**
     * All students sorted with the given comparator
     * @throws ValidationException if the comparator is null
     */
    @Transactional(readOnly = true)
    public List<StudentDTO> getAllStudentsSorted(Comparator<Student> comparator) {
        return toDtos(() -> registry().getAllStudentsSorted(comparator));
    }

    /**
     * All students sorted by one of the built-in orders
     * @param sortBy "name" (default), "gpa" (GPA descending, then name) or "domain" (e-mail domain, then name)
     * @throws ValidationException if sortBy is not one of the supported values
     */
    @Transactional(readOnly = true)
    public List<StudentDTO> getAllStudentsSorted(String sortBy) {
        String key = sortBy == null || sortBy.trim().isEmpty() ? "name" : sortBy.trim().toLowerCase();
        switch (key) {
            case "name":
                return getAllStudentsSorted(new StudentNameComparator());
            case "gpa":
                return getAllStudentsSorted(new StudentGpaNameComparator());
            case "domain":
                return getAllStudentsSorted(new StudentEmailDomainComparator());
            default:
                throw new ValidationException("Unknown sort order: " + sortBy + ". Valid values are: name, gpa, domain");
        }
    }

    /**
     * Number of students per letter grade (A, B, C, D, F)
     */
    @Transactional(readOnly = true)
    public Map<String, Integer> getGpaDistribution() {
        return new LinkedHashMap<>(registry().getGpaDistribution());
    }

    /**
     * The N students with the highest GPA
     * @throws ValidationException if n is negative
     */
    @Transactional(readOnly = true)
    public List<StudentDTO> getTopStudents(int n) {
        return toDtos(() -> registry().getTopStudents(n));
    }

    /**
     * Students whose GPA is at or above the given percentile (0-100)
     * @throws ValidationException if the percentile is outside 0-100
     */
    @Transactional(readOnly = true)
    public List<StudentDTO> getStudentsByGpaPercentile(double percentile) {
        return toDtos(() -> registry().getStudentsByGpaPercentile(percentile));
    }

    /**
     * Recalculate and store the GPA of a student from the grades of his registrations
     * (credit-weighted, A=4.0 ... F=0.0; registrations without a valid grade are ignored).
     * @param id the student id
     * @return the updated student DTO
     * @throws ResourceNotFoundException if the student does not exist
     */
    public StudentDTO calculateGpa(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student", "id", id));

        Map<Course, String> grades = new LinkedHashMap<>();
        for (Registration registration : student.getRegistrations()) {
            if (registration.getCourse() != null && registration.getGrade() != null) {
                grades.put(registration.getCourse(), registration.getGrade());
            }
        }
        student.calculateGpa(grades);

        Student savedStudent = studentRepository.save(student);
        return StudentDTO.fromEntity(savedStudent);
    }

    private StudentRegistry registry() {
        return new StudentRegistry(studentRepository.findAll());
    }

    /**
     * Run a registry operation and convert the result to DTOs; invalid arguments detected by the
     * registry (IllegalArgumentException) are reported as ValidationException (HTTP 400).
     */
    private List<StudentDTO> toDtos(Supplier<List<Student>> operation) {
        try {
            return operation.get().stream()
                    .map(StudentDTO::fromEntity)
                    .collect(Collectors.toList());
        } catch (IllegalArgumentException e) {
            throw new ValidationException(e.getMessage(), e);
        }
    }

    // Private validation methods

    private void validateStudentForCreation(StudentDTO studentDTO) {
        if (studentDTO == null) {
            throw new ValidationException("Student data cannot be null");
        }

        validateRequiredFields(studentDTO);

        // Check for duplicate student ID
        if (studentRepository.existsByStudentId(studentDTO.getStudentId())) {
            throw new ValidationException("Student ID already exists: " + studentDTO.getStudentId());
        }

        // Check for duplicate email
        if (studentRepository.findByEmail(studentDTO.getEmail()).isPresent()) {
            throw new ValidationException("Email already exists: " + studentDTO.getEmail());
        }
    }

    private void validateStudentForUpdate(StudentDTO studentDTO, Student existingStudent) {
        if (studentDTO == null) {
            throw new ValidationException("Student data cannot be null");
        }

        validateRequiredFields(studentDTO);

        // Check if student ID is being changed to an existing one
        if (!existingStudent.getStudentId().equals(studentDTO.getStudentId())) {
            if (studentRepository.existsByStudentId(studentDTO.getStudentId())) {
                throw new ValidationException("Student ID already exists: " + studentDTO.getStudentId());
            }
        }

        // Check if email is being changed to an existing one
        if (!existingStudent.getEmail().equals(studentDTO.getEmail())) {
            if (studentRepository.findByEmail(studentDTO.getEmail()).isPresent()) {
                throw new ValidationException("Email already exists: " + studentDTO.getEmail());
            }
        }
    }

    private void validateRequiredFields(StudentDTO studentDTO) {
        if (studentDTO.getName() == null || studentDTO.getName().trim().isEmpty()) {
            throw new ValidationException("Name is required");
        }

        if (studentDTO.getEmail() == null || studentDTO.getEmail().trim().isEmpty()) {
            throw new ValidationException("Email is required");
        }

        if (studentDTO.getStudentId() == null || studentDTO.getStudentId().trim().isEmpty()) {
            throw new ValidationException("Student ID is required");
        }

        if (studentDTO.getEnrollmentDate() == null) {
            throw new ValidationException("Enrollment date is required");
        }

        if (studentDTO.getEnrollmentDate().isAfter(LocalDate.now())) {
            throw new ValidationException("Enrollment date cannot be in the future");
        }

        if (!Student.isValidEmail(studentDTO.getEmail())) {
            throw new ValidationException("Student email must be a valid " + Student.EMAIL_DOMAIN + " address: " + studentDTO.getEmail());
        }

        if (studentDTO.getAge() != null && !Student.isValidAge(studentDTO.getAge())) {
            throw new ValidationException("Age must be between " + Student.MIN_AGE + " and " + Student.MAX_AGE);
        }

        Double gpa = studentDTO.getGpa();
        if (gpa != null && (gpa.isNaN() || gpa < 0.0 || gpa > 4.0)) {
            throw new ValidationException("GPA must be between 0.0 and 4.0");
        }
    }

    private void validateStudentId(String studentId) {
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new ValidationException("Student ID cannot be null or empty");
        }
    }

    private void validateEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new ValidationException("Email cannot be null or empty");
        }
    }

    private void validateClassEnrollment(Student student, Clazz clazz) {
        // Check if student is already enrolled in the class
        if (student.getClasses().contains(clazz)) {
            throw new ValidationException("Student is already enrolled in class: " + clazz.getName());
        }

        // Check class capacity
        if (clazz.getStudents().size() >= clazz.getMaxCapacity()) {
            throw new ValidationException("Class has reached maximum capacity: " + clazz.getMaxCapacity());
        }
    }
}