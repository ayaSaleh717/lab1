package com.bootcamp.onlineschool.dto;

import com.bootcamp.onlineschool.entity.Student;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Schema(description = "Student data transfer object extending user information with student-specific details")
public class StudentDTO extends UserDTO {

    @Schema(description = "Unique student identifier", example = "STU001", required = true)
    @NotBlank(message = "Student ID is required")
    @Size(min = 3, max = 20, message = "Student ID must be between 3 and 20 characters")
    private String studentId;

    @Schema(description = "Date when the student enrolled", example = "2023-01-15", required = true)
    @NotNull(message = "Enrollment date is required")
    @Past(message = "Enrollment date must be in the past")
    private LocalDate enrollmentDate;

    @Schema(description = "Age of the student (16-100). Optional for legacy records", example = "20")
    @Min(value = 16, message = "Age must be between 16 and 100")
    @Max(value = 100, message = "Age must be between 16 and 100")
    private Integer age;

    @Schema(description = "Grade point average (0.0-4.0)", example = "3.5")
    @DecimalMin(value = "0.0", message = "GPA must be between 0.0 and 4.0")
    @DecimalMax(value = "4.0", message = "GPA must be between 0.0 and 4.0")
    private Double gpa;

    @Schema(description = "List of class IDs the student is enrolled in", example = "[1, 2, 3]")
    private Set<Long> classIds = new HashSet<>();
    
    @Schema(description = "List of registration IDs for the student", example = "[1, 2, 3]")
    private Set<Long> registrationIds = new HashSet<>();

    // Default constructor
    public StudentDTO() {
        super();
    }

    // Constructor with required fields
    public StudentDTO(String name, String email, String studentId, LocalDate enrollmentDate) {
        super(name, email);
        this.studentId = studentId;
        this.enrollmentDate = enrollmentDate;
    }

    // Constructor with all fields
    public StudentDTO(Long id, String name, String email, LocalDateTime createdAt, LocalDateTime updatedAt,
                     String studentId, LocalDate enrollmentDate) {
        super(id, name, email, createdAt, updatedAt);
        this.studentId = studentId;
        this.enrollmentDate = enrollmentDate;
    }

    // Constructor with required fields + age
    public StudentDTO(String name, String email, String studentId, LocalDate enrollmentDate, Integer age) {
        this(name, email, studentId, enrollmentDate);
        this.age = age;
    }

    // Getters and Setters
    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public Double getGpa() {
        return gpa;
    }

    public void setGpa(Double gpa) {
        this.gpa = gpa;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public LocalDate getEnrollmentDate() {
        return enrollmentDate;
    }

    public void setEnrollmentDate(LocalDate enrollmentDate) {
        this.enrollmentDate = enrollmentDate;
    }

    public Set<Long> getClassIds() {
        return classIds;
    }

    public void setClassIds(Set<Long> classIds) {
        this.classIds = classIds;
    }

    public Set<Long> getRegistrationIds() {
        return registrationIds;
    }

    public void setRegistrationIds(Set<Long> registrationIds) {
        this.registrationIds = registrationIds;
    }

    // Utility method to convert from Entity to DTO
    public static StudentDTO fromEntity(Student student) {
        if (student == null) {
            return null;
        }

        StudentDTO dto = new StudentDTO(
            student.getId(),
            student.getName(),
            student.getEmail(),
            student.getCreatedAt(),
            student.getUpdatedAt(),
            student.getStudentId(),
            student.getEnrollmentDate()
        );
        dto.setAge(student.getAge());
        dto.setGpa(student.getGpa());
        dto.setRole(student.getRole());

        // Convert class relationships to IDs
        if (student.getClasses() != null) {
            student.getClasses().forEach(clazz -> dto.getClassIds().add(clazz.getId()));
        }

        // Convert registration relationships to IDs
        if (student.getRegistrations() != null) {
            student.getRegistrations().forEach(registration -> dto.getRegistrationIds().add(registration.getId()));
        }

        return dto;
    }

    // Utility method to convert from DTO to Entity (for updates)
    public Student toEntity() {
        Student student = new Student();
        student.setId(this.getId());
        student.setName(this.getName());
        student.setEmail(this.getEmail());
        student.setStudentId(this.studentId);
        student.setEnrollmentDate(this.enrollmentDate);
        if (this.age != null) {
            student.setAge(this.age);
        }
        if (this.gpa != null) {
            student.setGpa(this.gpa);
        }
        student.setCreatedAt(this.getCreatedAt());
        student.setUpdatedAt(this.getUpdatedAt());
        return student;
    }

    @Override
    public String toString() {
        return "StudentDTO{" +
                "id=" + getId() +
                ", name='" + getName() + '\'' +
                ", email='" + getEmail() + '\'' +
                ", studentId='" + studentId + '\'' +
                ", enrollmentDate=" + enrollmentDate +
                ", age=" + age +
                ", gpa=" + gpa +
                ", classIds=" + classIds +
                ", registrationIds=" + registrationIds +
                ", createdAt=" + getCreatedAt() +
                ", updatedAt=" + getUpdatedAt() +
                '}';
    }
}