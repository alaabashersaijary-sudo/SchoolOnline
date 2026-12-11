package com.bootcamp.onlineschool.homework.comparator;

import com.bootcamp.onlineschool.homework.model.Student;

import java.util.Comparator;

/** E-mail domain (case-insensitive), then name; null students sort last (Exercise 8). */
public class StudentEmailDomainComparator implements Comparator<Student> {

    private static final Comparator<Student> DELEGATE = Comparator.nullsLast(
            Comparator.comparing(StudentEmailDomainComparator::domainOf,
                            Comparator.nullsLast(Comparator.<String>naturalOrder()))
                    .thenComparing(new StudentNameComparator()));

    /** @return lower-cased text after the last '@', or null if there is none */
    static String domainOf(Student s) {
        String email = s.getEmail();
        int at = email == null ? -1 : email.lastIndexOf('@');
        return at < 0 ? null : email.substring(at + 1).toLowerCase();
    }

    @Override
    public int compare(Student a, Student b) {
        return DELEGATE.compare(a, b);
    }
}
