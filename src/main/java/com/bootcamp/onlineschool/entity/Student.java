package com.bootcamp.onlineschool.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import com.bootcamp.onlineschool.util.GradeScale;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Entity
@Table(name = "students")
public class Student extends User {

    /** Minimum allowed age (inclusive). */
    public static final int MIN_AGE = 16;
    /** Maximum allowed age (inclusive). */
    public static final int MAX_AGE = 100;
    /** The only e-mail domain accepted for students. */
    public static final String EMAIL_DOMAIN = "@school.edu";

    @NotBlank(message = "Student ID is required")
    @Size(min = 3, max = 20, message = "Student ID must be between 3 and 20 characters")
    @Column(name = "student_id", nullable = false, unique = true, length = 20)
    private String studentId;

    @NotNull(message = "Enrollment date is required")
    @Past(message = "Enrollment date must be in the past")
    @Column(name = "enrollment_date", nullable = false)
    private LocalDate enrollmentDate;

    @ManyToMany(mappedBy = "students", fetch = FetchType.EAGER, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private Set<Clazz> classes = new HashSet<>();

    @OneToMany(mappedBy = "student", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Registration> registrations = new HashSet<>();

    // Nullable on purpose: rows created before the age field existed have no age.
    @Min(value = MIN_AGE, message = "Age must be between 16 and 100")
    @Max(value = MAX_AGE, message = "Age must be between 16 and 100")
    @Column(name = "age")
    private Integer age;

    // Nullable in the database (legacy rows); getGpa() returns 0.0 when no GPA has been calculated yet.
    @Column(name = "gpa")
    private Double gpa;

    // Default constructor
    public Student() {
        super();
    }

    // Constructor with required fields
    public Student(String name, String email, String studentId, LocalDate enrollmentDate) {
        super(name, email);
        this.studentId = studentId;
        this.enrollmentDate = enrollmentDate;
    }

    // Constructor with required fields + age (validated)
    public Student(String name, String email, String studentId, LocalDate enrollmentDate, int age) {
        this(name, email, studentId, enrollmentDate);
        setAge(age);
    }

    // ------------------------------------------------------------------ Validation helpers

    /**
     * Check that an age is within [16, 100].
     *
     * @param age the age to check (null is not valid)
     * @return true if the age is valid
     */
    public static boolean isValidAge(Integer age) {
        return age != null && age >= MIN_AGE && age <= MAX_AGE;
    }

    /**
     * Check a student e-mail address. It must contain "@" and ".", have a non-empty local part
     * and end with "@school.edu" (the domain is compared ignoring case).
     *
     * @param email the e-mail to check
     * @return true if the e-mail is valid
     */
    public static boolean isValidEmail(String email) {
        if (email == null) {
            return false;
        }
        String value = email.trim();
        if (value.isEmpty() || value.chars().anyMatch(Character::isWhitespace)) {
            return false;
        }
        if (!value.contains("@") || !value.contains(".")) {
            return false;
        }
        if (value.indexOf('@') != value.lastIndexOf('@')) {
            return false;
        }
        return value.length() > EMAIL_DOMAIN.length()
                && value.toLowerCase(Locale.ROOT).endsWith(EMAIL_DOMAIN);
    }

    @Override
    public String getRole() {
        return "Student";
    }

    // Getters and Setters
    public Integer getAge() {
        return age;
    }

    /**
     * Set the age.
     *
     * @param age the new age, between 16 and 100 (inclusive)
     * @throws IllegalArgumentException if the age is null or out of range
     */
    public void setAge(Integer age) {
        if (!isValidAge(age)) {
            throw new IllegalArgumentException("Age must be between " + MIN_AGE + " and " + MAX_AGE
                    + (age == null ? " (age is required)" : " but was " + age));
        }
        this.age = age;
    }

    /**
     * @return the GPA (0.0 if it has not been calculated yet)
     */
    public double getGpa() {
        return gpa == null ? 0.0 : gpa;
    }

    /**
     * Set the GPA.
     *
     * @param gpa a value between 0.0 and 4.0
     * @throws IllegalArgumentException if the value is NaN or outside [0.0, 4.0]
     */
    public void setGpa(double gpa) {
        if (Double.isNaN(gpa) || gpa < 0.0 || gpa > 4.0) {
            throw new IllegalArgumentException("GPA must be between 0.0 and 4.0 but was " + gpa);
        }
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

    public Set<Clazz> getClasses() {
        return classes;
    }

    public void setClasses(Set<Clazz> classes) {
        this.classes = classes;
    }

    public Set<Registration> getRegistrations() {
        return registrations;
    }

    public void setRegistrations(Set<Registration> registrations) {
        this.registrations = registrations;
    }

    // Helper methods for managing relationships
    public void addClazz(Clazz clazz) {
        classes.add(clazz);
        clazz.getStudents().add(this);
    }

    public void removeClazz(Clazz clazz) {
        classes.remove(clazz);
        clazz.getStudents().remove(this);
    }

    public void addRegistration(Registration registration) {
        registrations.add(registration);
        registration.setStudent(this);
    }

    public void removeRegistration(Registration registration) {
        registrations.remove(registration);
        registration.setStudent(null);
    }

    // ------------------------------------------------------------------ Course enrollment

    private static boolean isEnrollmentActive(Registration registration) {
        return registration != null && !Registration.STATUS_DROPPED.equalsIgnoreCase(registration.getStatus());
    }

    /**
     * Enroll the student in a course by creating an ACTIVE {@link Registration}.
     * A previously dropped registration for the same course is re-activated.
     *
     * @param course the course
     * @return true if the student was enrolled, false if already enrolled (duplicate prevented)
     * @throws IllegalArgumentException if the course is null
     */
    public boolean enrollInCourse(Course course) {
        if (course == null) {
            throw new IllegalArgumentException("Course cannot be null");
        }
        for (Registration registration : registrations) {
            if (course.equals(registration.getCourse())) {
                if (isEnrollmentActive(registration)) {
                    return false;
                }
                registration.setStatus(Registration.STATUS_ACTIVE);
                registration.setRegistrationDate(LocalDate.now());
                return true;
            }
        }
        Registration registration = new Registration(LocalDate.now(), Registration.STATUS_ACTIVE, this, course);
        addRegistration(registration);
        course.getRegistrations().add(registration);
        return true;
    }

    /**
     * Drop an enrolled course. Following the project convention the registration is kept for
     * history and its status becomes DROPPED.
     *
     * @param courseId the id of the course to drop
     * @return true if the course was dropped, false if the student is not enrolled in it
     * @throws IllegalArgumentException if courseId is null
     */
    public boolean dropCourse(Long courseId) {
        if (courseId == null) {
            throw new IllegalArgumentException("Course id cannot be null");
        }
        for (Registration registration : registrations) {
            if (isEnrollmentActive(registration)
                    && registration.getCourse() != null
                    && courseId.equals(registration.getCourse().getId())) {
                registration.setStatus(Registration.STATUS_DROPPED);
                return true;
            }
        }
        return false;
    }

    /**
     * Courses the student is currently enrolled in (registrations that are not DROPPED),
     * sorted by name (case-insensitive, null names last).
     *
     * @return a new list (modifying it does not change the student)
     */
    public List<Course> getEnrolledCourses() {
        List<Course> courses = new ArrayList<>();
        for (Registration registration : registrations) {
            if (isEnrollmentActive(registration) && registration.getCourse() != null) {
                courses.add(registration.getCourse());
            }
        }
        courses.sort(Comparator.comparing(Course::getName, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)));
        return courses;
    }

    /**
     * @return the sum of the credits of all the enrolled courses (courses without credits count as 0)
     */
    public int getTotalCredits() {
        return getEnrolledCourses().stream()
                .mapToInt(course -> course.getCredits() == null ? 0 : course.getCredits())
                .sum();
    }

    // ------------------------------------------------------------------ GPA

    /**
     * Calculate the credit-weighted GPA from a map of course to letter grade
     * (A=4.0, B=3.0, C=2.0, D=1.0, F=0.0) and store it in this student's GPA field.
     * Invalid grades and courses without credits are ignored; an empty map gives 0.0.
     *
     * @param grades the grades per course
     * @return the calculated GPA
     */
    public double calculateGpa(Map<Course, String> grades) {
        double result = GradeScale.calculateWeightedGpa(grades);
        setGpa(result);
        return result;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Student)) return false;
        Student student = (Student) o;
        // If both have IDs, use parent equals (which compares IDs)
        if (getId() != null && student.getId() != null) {
            return super.equals(o);
        }
        // If no IDs, compare by studentId
        return studentId != null && studentId.equals(student.studentId);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "Student{" +
                "id=" + getId() +
                ", name='" + getName() + '\'' +
                ", email='" + getEmail() + '\'' +
                ", studentId='" + studentId + '\'' +
                ", enrollmentDate=" + enrollmentDate +
                ", age=" + age +
                ", gpa=" + getGpa() +
                ", createdAt=" + getCreatedAt() +
                ", updatedAt=" + getUpdatedAt() +
                '}';
    }
}