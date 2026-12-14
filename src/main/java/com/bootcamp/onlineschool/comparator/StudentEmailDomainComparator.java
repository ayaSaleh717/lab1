package com.bootcamp.onlineschool.comparator;

import com.bootcamp.onlineschool.entity.Student;
import com.bootcamp.onlineschool.util.EmailUtils;

import java.util.Comparator;

/**
 * Sorts students by e-mail domain (case-insensitive), then by name.
 * Students without a usable e-mail domain, and null students, are placed last.
 */
public class StudentEmailDomainComparator implements Comparator<Student> {

    private static final Comparator<Student> NOT_NULL_COMPARATOR =
            Comparator.comparing((Student s) -> EmailUtils.domainOf(s.getEmail()),
                            Comparator.nullsLast(Comparator.<String>naturalOrder()))
                    .thenComparing(new StudentNameComparator());

    private static final Comparator<Student> DELEGATE = Comparator.nullsLast(NOT_NULL_COMPARATOR);

    @Override
    public int compare(Student a, Student b) {
        return DELEGATE.compare(a, b);
    }
}
