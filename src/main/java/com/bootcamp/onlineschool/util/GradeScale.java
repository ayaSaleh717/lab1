package com.bootcamp.onlineschool.util;

import com.bootcamp.onlineschool.entity.Course;

import java.util.Map;
import java.util.OptionalDouble;

/**
 * Letter grade -> grade points mapping and weighted GPA calculation.
 * <p>
 * Scale: A = 4.0, B = 3.0, C = 2.0, D = 1.0, F = 0.0.
 * This class has no Spring/JPA dependency so it can be unit-tested in isolation.
 */
public final class GradeScale {

    private GradeScale() {
    }

    /**
     * Convert a letter grade to grade points.
     *
     * @param grade the letter grade (case-insensitive, surrounding spaces ignored)
     * @return the grade points, or {@link OptionalDouble#empty()} if the grade is null/blank/unknown
     */
    public static OptionalDouble pointsFor(String grade) {
        if (grade == null) {
            return OptionalDouble.empty();
        }
        switch (grade.trim().toUpperCase()) {
            case "A":
                return OptionalDouble.of(4.0);
            case "B":
                return OptionalDouble.of(3.0);
            case "C":
                return OptionalDouble.of(2.0);
            case "D":
                return OptionalDouble.of(1.0);
            case "F":
                return OptionalDouble.of(0.0);
            default:
                return OptionalDouble.empty();
        }
    }

    /**
     * Calculate the credit-weighted GPA: sum(points * credits) / sum(credits).
     * <p>
     * Entries with a null course, a null/non-positive credit value or an invalid grade are
     * skipped (they count neither in the numerator nor in the denominator).
     *
     * @param grades map of course to letter grade (may be null or empty)
     * @return the weighted GPA, or 0.0 when there is no valid entry
     */
    public static double calculateWeightedGpa(Map<Course, String> grades) {
        if (grades == null || grades.isEmpty()) {
            return 0.0;
        }

        double totalPoints = 0.0;
        int totalCredits = 0;

        for (Map.Entry<Course, String> entry : grades.entrySet()) {
            Course course = entry.getKey();
            if (course == null || course.getCredits() == null || course.getCredits() <= 0) {
                continue;
            }
            OptionalDouble points = pointsFor(entry.getValue());
            if (points.isEmpty()) {
                continue;
            }
            totalPoints += points.getAsDouble() * course.getCredits();
            totalCredits += course.getCredits();
        }

        return totalCredits == 0 ? 0.0 : totalPoints / totalCredits;
    }
}
