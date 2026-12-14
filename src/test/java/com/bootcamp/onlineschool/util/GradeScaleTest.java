package com.bootcamp.onlineschool.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class GradeScaleTest {

    @ParameterizedTest
    @CsvSource({"A,4.0", "B,3.0", "C,2.0", "D,1.0", "F,0.0", "a,4.0", "' b ',3.0"})
    void pointsFor_ValidGrade_ShouldMapToPoints(String grade, double expected) {
        assertEquals(expected, GradeScale.pointsFor(grade).getAsDouble(), 1e-9);
    }

    @ParameterizedTest
    @CsvSource(value = {"E", "AA", "A+", "''", "' '", "1"})
    void pointsFor_InvalidGrade_ShouldBeEmpty(String grade) {
        assertTrue(GradeScale.pointsFor(grade).isEmpty());
    }

    @Test
    void pointsFor_Null_ShouldBeEmpty() {
        assertTrue(GradeScale.pointsFor(null).isEmpty());
    }
}
