package com.bootcamp.onlineschool.homework;

import com.bootcamp.onlineschool.homework.comparator.StudentEmailDomainComparator;
import com.bootcamp.onlineschool.homework.comparator.StudentGpaNameComparator;
import com.bootcamp.onlineschool.homework.comparator.StudentNameComparator;
import com.bootcamp.onlineschool.homework.model.Student;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class StudentComparatorsTest {

    private static Student s(String id, String name, String email, double gpa) {
        return new Student(id, name, email, 20, gpa);
    }

    /** Student whose email bypasses the school.edu rule, to exercise domain ordering. */
    private static Student withEmail(String id, String name, String email) {
        return new Student(id, name, "x@school.edu", 20, 1) {
            @Override
            public String getEmail() {
                return email;
            }
        };
    }

    private static List<String> sortedIds(List<Student> list, java.util.Comparator<Student> c) {
        List<Student> copy = new ArrayList<>(list);
        copy.sort(c);
        return copy.stream().map(Student::getId).toList();
    }

    @Test
    void nameCaseInsensitive() {
        List<Student> l = List.of(s("1", "bob", "b@school.edu", 1), s("2", "Alice", "a@school.edu", 1),
                s("3", "CARL", "c@school.edu", 1));
        assertEquals(List.of("2", "1", "3"), sortedIds(l, new StudentNameComparator()));
    }

    @Test
    void nameTiesAreEqual() {
        assertEquals(0, new StudentNameComparator().compare(
                s("1", "amy", "a@school.edu", 1), s("2", "AMY", "b@school.edu", 2)));
    }

    @Test
    void emptyAndSingle() {
        assertTrue(sortedIds(List.of(), new StudentNameComparator()).isEmpty());
        List<Student> one = List.of(s("1", "A", "a@school.edu", 1));
        assertEquals(List.of("1"), sortedIds(one, new StudentNameComparator()));
        assertEquals(List.of("1"), sortedIds(one, new StudentGpaNameComparator()));
        assertEquals(List.of("1"), sortedIds(one, new StudentEmailDomainComparator()));
    }

    @Test
    void nullStudentsSortLast() {
        Student a = s("1", "A", "a@school.edu", 1);
        for (java.util.Comparator<Student> c : List.<java.util.Comparator<Student>>of(
                new StudentNameComparator(), new StudentGpaNameComparator(), new StudentEmailDomainComparator())) {
            List<Student> l = new ArrayList<>(Arrays.asList(null, a, null));
            l.sort(c);
            assertSame(a, l.get(0));
            assertNull(l.get(1));
            assertEquals(0, c.compare(null, null));
        }
    }

    @Test
    void gpaDescendingThenName() {
        List<Student> l = List.of(
                s("1", "Zed", "z@school.edu", 3.0),
                s("2", "amy", "a@school.edu", 3.0),
                s("3", "Low", "l@school.edu", 1.0),
                s("4", "Top", "t@school.edu", 4.0));
        assertEquals(List.of("4", "2", "1", "3"), sortedIds(l, new StudentGpaNameComparator()));
    }

    @Test
    void domainThenName() {
        List<Student> l = List.of(
                withEmail("1", "Zed", "z@school.edu"),
                withEmail("2", "Amy", "a@SCHOOL.edu"),
                withEmail("3", "Bob", "b@alpha.org"),
                withEmail("4", "Ann", "ann@school.edu"),
                withEmail("5", "Nomail", "no-at-sign"));
        assertEquals(List.of("3", "2", "4", "1", "5"), sortedIds(l, new StudentEmailDomainComparator()));
    }

    @Test
    void sortingIsStableUnderShuffle() {
        List<Student> l = new ArrayList<>(List.of(
                s("1", "A", "a@school.edu", 4.0), s("2", "B", "b@school.edu", 3.0),
                s("3", "C", "c@school.edu", 2.0)));
        Collections.shuffle(l, new java.util.Random(7));
        assertEquals(List.of("1", "2", "3"), sortedIds(l, new StudentGpaNameComparator()));
    }
}
