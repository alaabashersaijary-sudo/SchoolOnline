package com.bootcamp.onlineschool.homework.comparator;

import com.bootcamp.onlineschool.homework.model.Student;

import java.util.Comparator;

/** Case-insensitive name ordering; null students/names sort last (Exercise 8). */
public class StudentNameComparator implements Comparator<Student> {

    private static final Comparator<String> NAMES = Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER);
    private static final Comparator<Student> DELEGATE =
            Comparator.nullsLast(Comparator.comparing(Student::getName, NAMES));

    @Override
    public int compare(Student a, Student b) {
        return DELEGATE.compare(a, b);
    }
}
