package com.bootcamp.onlineschool.registry;

import com.bootcamp.onlineschool.comparator.StudentGpaNameComparator;
import com.bootcamp.onlineschool.entity.Student;
import com.bootcamp.onlineschool.util.EmailUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * In-memory registry of students offering search, filter, sorting and statistics operations
 * implemented with the Streams API.
 * <p>
 * It is a plain Java class (no Spring/JPA): {@code StudentService} loads the students from the
 * database, wraps them in a registry and delegates the analysis to it, which also makes all the
 * logic easy to unit-test.
 */
public class StudentRegistry {

    /** GPA distribution keys, in display order. */
    public static final List<String> GRADE_LETTERS = List.of("A", "B", "C", "D", "F");

    private final List<Student> students = new ArrayList<>();

    public StudentRegistry() {
    }

    /**
     * Create a registry from existing students (null elements are ignored).
     */
    public StudentRegistry(Collection<Student> initialStudents) {
        if (initialStudents != null) {
            initialStudents.stream().filter(Objects::nonNull).forEach(students::add);
        }
    }

    /**
     * Add a student to the registry.
     *
     * @throws IllegalArgumentException if the student is null
     */
    public void addStudent(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student cannot be null");
        }
        students.add(student);
    }

    public int size() {
        return students.size();
    }

    public boolean isEmpty() {
        return students.isEmpty();
    }

    /**
     * @return an unmodifiable snapshot of all the students
     */
    public List<Student> getAllStudents() {
        return Collections.unmodifiableList(new ArrayList<>(students));
    }

    // ---------------------------------------------------------------- Exercise 3

    /**
     * Find a student by e-mail (exact match, case-insensitive, surrounding spaces ignored).
     *
     * @param email the e-mail to look for
     * @return the student, or null if not found or if the e-mail is null/blank
     */
    public Student findStudentByEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return null;
        }
        String wanted = email.trim();
        return students.stream()
                .filter(s -> s.getEmail() != null && s.getEmail().trim().equalsIgnoreCase(wanted))
                .findFirst()
                .orElse(null);
    }

    // ---------------------------------------------------------------- Exercise 6

    /**
     * Students whose GPA is within [min, max] (both boundaries inclusive).
     *
     * @throws IllegalArgumentException if min or max is NaN, or if min is greater than max
     */
    public List<Student> findStudentsByGpaRange(double min, double max) {
        if (Double.isNaN(min) || Double.isNaN(max)) {
            throw new IllegalArgumentException("GPA range limits must be numbers");
        }
        if (min > max) {
            throw new IllegalArgumentException("Minimum GPA (" + min + ") cannot be greater than maximum GPA (" + max + ")");
        }
        return students.stream()
                .filter(s -> s.getGpa() >= min && s.getGpa() <= max)
                .collect(Collectors.toList());
    }

    /**
     * Students whose e-mail domain equals the given domain. The comparison ignores case and the
     * domain may be written with or without a leading '@' ("school.edu" or "@school.edu").
     *
     * @throws IllegalArgumentException if the domain is null or blank
     */
    public List<Student> findStudentsByEmailDomain(String domain) {
        if (domain == null || domain.trim().isEmpty()) {
            throw new IllegalArgumentException("Email domain cannot be null or empty");
        }
        String wanted = domain.trim().toLowerCase(Locale.ROOT);
        if (wanted.startsWith("@")) {
            wanted = wanted.substring(1);
        }
        final String finalWanted = wanted;
        return students.stream()
                .filter(s -> finalWanted.equals(EmailUtils.domainOf(s.getEmail())))
                .collect(Collectors.toList());
    }

    // ---------------------------------------------------------------- Exercise 8

    /**
     * All students sorted with the given comparator (the registry itself is not modified).
     *
     * @throws IllegalArgumentException if the comparator is null
     */
    public List<Student> getAllStudentsSorted(Comparator<Student> comparator) {
        if (comparator == null) {
            throw new IllegalArgumentException("Comparator cannot be null");
        }
        return students.stream().sorted(comparator).collect(Collectors.toList());
    }

    // ---------------------------------------------------------------- Exercise 9

    /**
     * Letter grade of a GPA: A (>= 3.7), B (>= 2.7), C (>= 1.7), D (>= 1.0), otherwise F.
     */
    public static String letterFor(double gpa) {
        if (gpa >= 3.7) {
            return "A";
        }
        if (gpa >= 2.7) {
            return "B";
        }
        if (gpa >= 1.7) {
            return "C";
        }
        if (gpa >= 1.0) {
            return "D";
        }
        return "F";
    }

    /**
     * Number of students per letter grade. All five keys (A, B, C, D, F) are always present, in
     * that order, with a count of 0 when no student falls in the bucket.
     */
    public Map<String, Integer> getGpaDistribution() {
        Map<String, Integer> distribution = new LinkedHashMap<>();
        GRADE_LETTERS.forEach(letter -> distribution.put(letter, 0));
        students.forEach(s -> distribution.merge(letterFor(s.getGpa()), 1, Integer::sum));
        return distribution;
    }

    /**
     * The N students with the highest GPA (ties are ordered by name).
     * N = 0 gives an empty list; N greater than the number of students gives all the students.
     *
     * @throws IllegalArgumentException if n is negative
     */
    public List<Student> getTopStudents(int n) {
        if (n < 0) {
            throw new IllegalArgumentException("N cannot be negative");
        }
        return students.stream()
                .sorted(new StudentGpaNameComparator())
                .limit(n)
                .collect(Collectors.toList());
    }

    /**
     * Students whose GPA is greater than or equal to the GPA at the given percentile.
     * <p>
     * The percentile GPA is computed by linear interpolation between the closest ranks, so with
     * GPAs [1, 2, 3, 4] the 50th percentile is 2.5 and the students with GPA 3 and 4 are returned.
     * The 0th percentile returns everyone, the 100th returns the student(s) with the maximum GPA.
     * The result is ordered best GPA first.
     *
     * @param percentile a value between 0 and 100
     * @throws IllegalArgumentException if the percentile is NaN or outside [0, 100]
     */
    public List<Student> getStudentsByGpaPercentile(double percentile) {
        if (Double.isNaN(percentile) || percentile < 0.0 || percentile > 100.0) {
            throw new IllegalArgumentException("Percentile must be between 0 and 100");
        }
        if (students.isEmpty()) {
            return new ArrayList<>();
        }

        double[] gpas = students.stream().mapToDouble(Student::getGpa).sorted().toArray();
        double position = percentile / 100.0 * (gpas.length - 1);
        int lower = (int) Math.floor(position);
        int upper = (int) Math.ceil(position);
        double threshold = gpas[lower] + (position - lower) * (gpas[upper] - gpas[lower]);

        return students.stream()
                .filter(s -> s.getGpa() >= threshold - 1e-9)
                .sorted(new StudentGpaNameComparator())
                .collect(Collectors.toList());
    }
}
