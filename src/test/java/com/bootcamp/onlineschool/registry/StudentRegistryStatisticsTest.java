package com.bootcamp.onlineschool.registry;

import com.bootcamp.onlineschool.entity.Student;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.bootcamp.onlineschool.registry.StudentRegistrySearchTest.student;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Exercise 9: GPA distribution, top N students and percentile queries.
 */
class StudentRegistryStatisticsTest {

    private static StudentRegistry registryWithGpas(double... gpas) {
        List<Student> students = new ArrayList<>();
        for (int i = 0; i < gpas.length; i++) {
            students.add(student("Student " + (char) ('A' + i), "s" + i + "@school.edu", gpas[i]));
        }
        return new StudentRegistry(students);
    }

    private static List<Double> gpasOf(List<Student> students) {
        List<Double> result = new ArrayList<>();
        students.forEach(s -> result.add(s.getGpa()));
        return result;
    }

    // ------------------------------------------------------------ distribution

    @ParameterizedTest
    @CsvSource({"4.0,A", "3.7,A", "3.69,B", "2.7,B", "2.69,C", "1.7,C", "1.69,D", "1.0,D", "0.99,F", "0.0,F"})
    void letterFor_ShouldRespectBucketBoundaries(double gpa, String letter) {
        assertEquals(letter, StudentRegistry.letterFor(gpa));
    }

    @Test
    void getGpaDistribution_VariousGpas_ShouldCountPerBucket() {
        StudentRegistry registry = registryWithGpas(4.0, 3.7, 3.0, 2.7, 2.0, 1.7, 1.0, 0.5, 0.0, 3.9);

        Map<String, Integer> distribution = registry.getGpaDistribution();

        assertEquals(3, distribution.get("A")); // 4.0, 3.7, 3.9
        assertEquals(2, distribution.get("B")); // 3.0, 2.7
        assertEquals(2, distribution.get("C")); // 2.0, 1.7
        assertEquals(1, distribution.get("D")); // 1.0
        assertEquals(2, distribution.get("F")); // 0.5, 0.0
    }

    @Test
    void getGpaDistribution_ShouldAlwaysContainAllLettersInOrder() {
        Map<String, Integer> distribution = registryWithGpas(3.9).getGpaDistribution();

        assertEquals(List.of("A", "B", "C", "D", "F"), new ArrayList<>(distribution.keySet()));
        assertEquals(1, distribution.get("A"));
        assertEquals(0, distribution.get("B"));
    }

    @Test
    void getGpaDistribution_EmptyRegistry_ShouldBeAllZeros() {
        Map<String, Integer> distribution = new StudentRegistry().getGpaDistribution();

        assertEquals(5, distribution.size());
        assertTrue(distribution.values().stream().allMatch(count -> count == 0));
    }

    @Test
    void getGpaDistribution_SingleStudent_ShouldCountOnlyOne() {
        Map<String, Integer> distribution = registryWithGpas(2.0).getGpaDistribution();

        assertEquals(1, distribution.get("C"));
        assertEquals(1, distribution.values().stream().mapToInt(Integer::intValue).sum());
    }

    // ------------------------------------------------------------ top N

    @Test
    void getTopStudents_ShouldReturnBestFirst() {
        StudentRegistry registry = registryWithGpas(2.0, 3.9, 3.0, 3.5);

        assertEquals(List.of(3.9, 3.5), gpasOf(registry.getTopStudents(2)));
    }

    @Test
    void getTopStudents_WithTies_ShouldBreakTiesByName() {
        StudentRegistry registry = registryWithGpas(3.0, 3.5, 3.5);

        List<Student> top = registry.getTopStudents(2);

        assertEquals(List.of(3.5, 3.5), gpasOf(top));
        assertEquals("Student B", top.get(0).getName());
        assertEquals("Student C", top.get(1).getName());
    }

    @Test
    void getTopStudents_NGreaterThanTotal_ShouldReturnEveryone() {
        assertEquals(3, registryWithGpas(1.0, 2.0, 3.0).getTopStudents(10).size());
    }

    @Test
    void getTopStudents_NIsZero_ShouldReturnEmptyList() {
        assertTrue(registryWithGpas(1.0, 2.0).getTopStudents(0).isEmpty());
    }

    @Test
    void getTopStudents_NegativeN_ShouldThrow() {
        assertThrows(IllegalArgumentException.class, () -> registryWithGpas(1.0).getTopStudents(-1));
    }

    @Test
    void getTopStudents_EmptyRegistry_ShouldReturnEmptyList() {
        assertTrue(new StudentRegistry().getTopStudents(3).isEmpty());
    }

    @Test
    void getTopStudents_SingleStudent_ShouldReturnThatStudent() {
        assertEquals(1, registryWithGpas(2.2).getTopStudents(5).size());
    }

    // ------------------------------------------------------------ percentile

    @Test
    void getStudentsByGpaPercentile_0th_ShouldReturnEveryone() {
        assertEquals(4, registryWithGpas(1.0, 2.0, 3.0, 4.0).getStudentsByGpaPercentile(0).size());
    }

    @Test
    void getStudentsByGpaPercentile_50th_ShouldReturnUpperHalf() {
        // median of [1,2,3,4] is 2.5
        assertEquals(List.of(4.0, 3.0), gpasOf(registryWithGpas(1.0, 3.0, 2.0, 4.0).getStudentsByGpaPercentile(50)));
    }

    @Test
    void getStudentsByGpaPercentile_50th_OddCount_ShouldIncludeMedianStudent() {
        assertEquals(List.of(3.0, 2.0), gpasOf(registryWithGpas(1.0, 2.0, 3.0).getStudentsByGpaPercentile(50)));
    }

    @Test
    void getStudentsByGpaPercentile_100th_ShouldReturnOnlyTheBest() {
        assertEquals(List.of(4.0), gpasOf(registryWithGpas(1.0, 2.0, 3.0, 4.0).getStudentsByGpaPercentile(100)));
    }

    @Test
    void getStudentsByGpaPercentile_100th_WithTiedBest_ShouldReturnAllTied() {
        assertEquals(List.of(4.0, 4.0), gpasOf(registryWithGpas(4.0, 2.0, 4.0).getStudentsByGpaPercentile(100)));
    }

    @Test
    void getStudentsByGpaPercentile_75th_ShouldInterpolate() {
        // [1,2,3,4] -> position 2.25 -> 3.25 -> only 4.0
        assertEquals(List.of(4.0), gpasOf(registryWithGpas(1.0, 2.0, 3.0, 4.0).getStudentsByGpaPercentile(75)));
    }

    @Test
    void getStudentsByGpaPercentile_EmptyRegistry_ShouldReturnEmptyList() {
        assertTrue(new StudentRegistry().getStudentsByGpaPercentile(50).isEmpty());
    }

    @Test
    void getStudentsByGpaPercentile_SingleStudent_ShouldReturnThatStudentForAnyPercentile() {
        StudentRegistry registry = registryWithGpas(3.3);

        assertEquals(1, registry.getStudentsByGpaPercentile(0).size());
        assertEquals(1, registry.getStudentsByGpaPercentile(50).size());
        assertEquals(1, registry.getStudentsByGpaPercentile(100).size());
    }

    @Test
    void getStudentsByGpaPercentile_OutOfRange_ShouldThrow() {
        StudentRegistry registry = registryWithGpas(1.0, 2.0);

        assertThrows(IllegalArgumentException.class, () -> registry.getStudentsByGpaPercentile(-1));
        assertThrows(IllegalArgumentException.class, () -> registry.getStudentsByGpaPercentile(100.1));
        assertThrows(IllegalArgumentException.class, () -> registry.getStudentsByGpaPercentile(Double.NaN));
    }
}
