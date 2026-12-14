package com.bootcamp.onlineschool.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "teachers")
public class Teacher extends User {

    @NotBlank(message = "Employee ID is required")
    @Size(min = 3, max = 20, message = "Employee ID must be between 3 and 20 characters")
    @Column(name = "employee_id", nullable = false, unique = true, length = 20)
    private String employeeId;

    @NotBlank(message = "Department is required")
    @Size(min = 2, max = 100, message = "Department must be between 2 and 100 characters")
    @Column(name = "department", nullable = false, length = 100)
    private String department;

    @NotNull(message = "Hire date is required")
    @Past(message = "Hire date must be in the past")
    @Column(name = "hire_date", nullable = false)
    private LocalDate hireDate;

    @OneToMany(mappedBy = "teacher", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Clazz> classes = new HashSet<>();

    // Default constructor
    public Teacher() {
        super();
    }

    // Constructor with required fields
    public Teacher(String name, String email, String employeeId, String department, LocalDate hireDate) {
        super(name, email);
        this.employeeId = employeeId;
        this.department = department;
        this.hireDate = hireDate;
    }

    // Getters and Setters
    public String getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public LocalDate getHireDate() {
        return hireDate;
    }

    public void setHireDate(LocalDate hireDate) {
        this.hireDate = hireDate;
    }

    public Set<Clazz> getClasses() {
        return classes;
    }

    public void setClasses(Set<Clazz> classes) {
        this.classes = classes;
    }

    // Helper methods for managing relationships
    public void addClazz(Clazz clazz) {
        classes.add(clazz);
        clazz.setTeacher(this);
    }

    public void removeClazz(Clazz clazz) {
        classes.remove(clazz);
        clazz.setTeacher(null);
    }

    @Override
    public String getRole() {
        return "Teacher";
    }

    /**
     * Courses taught by this teacher: the distinct courses of all the classes the teacher gives,
     * sorted by name (case-insensitive, null names last).
     *
     * @return a new list (modifying it does not change the teacher)
     */
    public List<Course> getCoursesTaught() {
        Set<Course> distinct = new LinkedHashSet<>();
        for (Clazz clazz : classes) {
            distinct.addAll(clazz.getCourses());
        }
        List<Course> result = new ArrayList<>(distinct);
        result.sort(Comparator.comparing(Course::getName, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)));
        return result;
    }

    /**
     * Assign a course to one of this teacher's classes. If the class does not belong to the
     * teacher yet it is added to the teacher's classes first.
     *
     * @param clazz  the class in which the course is taught
     * @param course the course to assign
     * @return true if the course was added, false if the class already had that course
     * @throws IllegalArgumentException if clazz or course is null
     */
    public boolean assignCourse(Clazz clazz, Course course) {
        if (clazz == null) {
            throw new IllegalArgumentException("Class cannot be null");
        }
        if (course == null) {
            throw new IllegalArgumentException("Course cannot be null");
        }
        if (!classes.contains(clazz)) {
            addClazz(clazz);
        }
        if (clazz.getCourses().contains(course)) {
            return false;
        }
        clazz.addCourse(course);
        return true;
    }

    /**
     * Stop teaching a course: the course is removed from every class of this teacher.
     *
     * @param course the course to remove
     * @return true if the course was taught by this teacher, false otherwise
     * @throws IllegalArgumentException if course is null
     */
    public boolean removeCourse(Course course) {
        if (course == null) {
            throw new IllegalArgumentException("Course cannot be null");
        }
        boolean removed = false;
        for (Clazz clazz : new ArrayList<>(classes)) {
            if (clazz.getCourses().contains(course)) {
                clazz.removeCourse(course);
                removed = true;
            }
        }
        return removed;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Teacher)) return false;
        Teacher teacher = (Teacher) o;
        // If both have IDs, use parent equals (which compares IDs)
        if (getId() != null && teacher.getId() != null) {
            return super.equals(o);
        }
        // If no IDs, compare by employeeId
        return employeeId != null && employeeId.equals(teacher.employeeId);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "Teacher{" +
                "id=" + getId() +
                ", name='" + getName() + '\'' +
                ", email='" + getEmail() + '\'' +
                ", employeeId='" + employeeId + '\'' +
                ", department='" + department + '\'' +
                ", hireDate=" + hireDate +
                ", createdAt=" + getCreatedAt() +
                ", updatedAt=" + getUpdatedAt() +
                '}';
    }
}