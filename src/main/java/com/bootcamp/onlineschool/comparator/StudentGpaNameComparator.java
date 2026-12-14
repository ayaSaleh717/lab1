package com.bootcamp.onlineschool.comparator;

import com.bootcamp.onlineschool.entity.Student;

import java.util.Comparator;

/**
 * Sorts students by GPA descending (best first); students with the same GPA are
 * ordered by name ascending (case-insensitive). Null students/names are placed last.
 */
public class StudentGpaNameComparator implements Comparator<Student> {

    private static final Comparator<Student> NOT_NULL_COMPARATOR =
            Comparator.comparingDouble(Student::getGpa).reversed()
                    .thenComparing(new StudentNameComparator());

    private static final Comparator<Student> DELEGATE = Comparator.nullsLast(NOT_NULL_COMPARATOR);

    @Override
    public int compare(Student a, Student b) {
        return DELEGATE.compare(a, b);
    }
}
