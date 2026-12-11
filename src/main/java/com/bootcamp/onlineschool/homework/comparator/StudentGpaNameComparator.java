package com.bootcamp.onlineschool.homework.comparator;

import com.bootcamp.onlineschool.homework.model.Student;

import java.util.Comparator;

/** GPA descending, then name ascending (case-insensitive); null students sort last (Exercise 8). */
public class StudentGpaNameComparator implements Comparator<Student> {

    private static final Comparator<Student> DELEGATE = Comparator.nullsLast(
            Comparator.comparingDouble(Student::getGpa).reversed()
                    .thenComparing(new StudentNameComparator()));

    @Override
    public int compare(Student a, Student b) {
        return DELEGATE.compare(a, b);
    }
}
