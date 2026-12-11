package com.bootcamp.onlineschool.homework;

import com.bootcamp.onlineschool.homework.model.Student;
import com.bootcamp.onlineschool.homework.registry.StudentRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class StudentRegistryTest {

    private StudentRegistry registry;

    private static Student s(String id, String name, String email, double gpa) {
        return new Student(id, name, email, 20, gpa);
    }

    private static List<String> ids(List<Student> list) {
        return list.stream().map(Student::getId).toList();
    }

    @BeforeEach
    void setUp() {
        registry = new StudentRegistry();
    }

    @Test
    void addRemoveGet() {
        Student a = s("1", "A", "a@school.edu", 3.0);
        assertTrue(registry.addStudent(a));
        assertFalse(registry.addStudent(s("1", "Dup", "dup@school.edu", 1.0)));
        assertEquals(1, registry.size());
        assertSame(a, registry.getStudent("1"));
        assertNull(registry.getStudent("2"));
        assertNull(registry.getStudent(null));
        assertThrows(IllegalArgumentException.class, () -> registry.addStudent(null));
        assertTrue(registry.removeStudent("1"));
        assertFalse(registry.removeStudent("1"));
        assertFalse(registry.removeStudent(null));
    }

    // Exercise 3
    @Test
    void findByEmail() {
        Student john = s("1", "John", "john@school.edu", 3.0);
        registry.addStudent(john);
        registry.addStudent(s("2", "Mary", "mary@school.edu", 3.0));
        assertSame(john, registry.findStudentByEmail("john@school.edu"));
        assertSame(john, registry.findStudentByEmail("JOHN@school.edu"));
        assertSame(john, registry.findStudentByEmail("  john@school.edu "));
        assertNull(registry.findStudentByEmail("nobody@school.edu"));
        assertNull(registry.findStudentByEmail(null));
        assertNull(registry.findStudentByEmail(""));
        assertNull(registry.findStudentByEmail("   "));
    }

    // Exercise 6
    @Test
    void gpaRange() {
        registry.addStudent(s("1", "A", "a@school.edu", 2.0));
        registry.addStudent(s("2", "B", "b@school.edu", 3.0));
        registry.addStudent(s("3", "C", "c@school.edu", 4.0));
        assertEquals(List.of("1", "2", "3"), ids(registry.findStudentsByGpaRange(2.0, 4.0)));
        assertEquals(List.of("2"), ids(registry.findStudentsByGpaRange(3.0, 3.0)));
        assertTrue(registry.findStudentsByGpaRange(0.0, 1.9).isEmpty());
        assertTrue(registry.findStudentsByGpaRange(4.0, 2.0).isEmpty());
        assertEquals(3, registry.findStudentsByGpaRange(0.0, 4.0).size());
    }

    @Test
    void gpaRangeOnEmptyRegistry() {
        assertTrue(registry.findStudentsByGpaRange(0, 4).isEmpty());
    }

    @Test
    void emailDomain() {
        registry.addStudent(s("1", "A", "a@school.edu", 2.0));
        registry.addStudent(s("2", "B", "b@school.edu", 3.0));
        assertEquals(List.of("1", "2"), ids(registry.findStudentsByEmailDomain("school.edu")));
        assertEquals(List.of("1", "2"), ids(registry.findStudentsByEmailDomain("@school.edu")));
        assertEquals(List.of("1", "2"), ids(registry.findStudentsByEmailDomain("SCHOOL.EDU")));
        assertTrue(registry.findStudentsByEmailDomain("gmail.com").isEmpty());
        assertTrue(registry.findStudentsByEmailDomain("chool.edu").isEmpty());
        assertTrue(registry.findStudentsByEmailDomain(null).isEmpty());
        assertTrue(registry.findStudentsByEmailDomain(" ").isEmpty());
        assertTrue(new StudentRegistry().findStudentsByEmailDomain("school.edu").isEmpty());
    }

    // Exercise 8 (registry side)
    @Test
    void sortedViews() {
        registry.addStudent(s("1", "bob", "b@school.edu", 3.0));
        registry.addStudent(s("2", "Alice", "a@school.edu", 3.0));
        registry.addStudent(s("3", "Carl", "c@school.edu", 3.9));
        assertEquals(List.of("2", "1", "3"), ids(registry.getStudentsSortedByName()));
        assertEquals(List.of("3", "2", "1"), ids(registry.getStudentsSortedByGpa()));
        assertEquals(List.of("3", "2", "1"),
                ids(registry.getAllStudentsSorted((x, y) -> y.getId().compareTo(x.getId()))));
        assertEquals(List.of("1", "2", "3"), ids(registry.getAllStudents()), "original order untouched");
        assertThrows(IllegalArgumentException.class, () -> registry.getAllStudentsSorted(null));
        assertTrue(new StudentRegistry().getAllStudentsSorted((x, y) -> 0).isEmpty());
    }

    // Exercise 9
    @Test
    void distribution() {
        double[] gpas = {4.0, 3.7, 3.69, 2.7, 2.69, 1.7, 1.69, 1.0, 0.99, 0.0};
        for (int i = 0; i < gpas.length; i++) {
            registry.addStudent(s("" + i, "N" + i, "n" + i + "@school.edu", gpas[i]));
        }
        Map<String, Integer> d = registry.getGpaDistribution();
        assertEquals(Map.of("A", 2, "B", 2, "C", 2, "D", 2, "F", 2), d);
        assertEquals(List.of("A", "B", "C", "D", "F"), List.copyOf(d.keySet()));
    }

    @Test
    void distributionEmptyAndSingle() {
        assertEquals(Map.of("A", 0, "B", 0, "C", 0, "D", 0, "F", 0), registry.getGpaDistribution());
        registry.addStudent(s("1", "A", "a@school.edu", 2.0));
        assertEquals(1, registry.getGpaDistribution().get("C"));
    }

    @Test
    void topStudents() {
        registry.addStudent(s("1", "Zed", "z@school.edu", 3.0));
        registry.addStudent(s("2", "Amy", "a@school.edu", 3.0));
        registry.addStudent(s("3", "Top", "t@school.edu", 4.0));
        registry.addStudent(s("4", "Low", "l@school.edu", 1.0));
        assertEquals(List.of("3"), ids(registry.getTopStudents(1)));
        assertEquals(List.of("3", "2"), ids(registry.getTopStudents(2)), "ties broken by name");
        assertEquals(List.of("3", "2", "1", "4"), ids(registry.getTopStudents(10)));
        assertTrue(registry.getTopStudents(0).isEmpty());
        assertTrue(registry.getTopStudents(-3).isEmpty());
        assertTrue(new StudentRegistry().getTopStudents(3).isEmpty());
    }

    @Test
    void percentiles() {
        for (int i = 1; i <= 4; i++) {
            registry.addStudent(s("" + i, "N" + i, "n" + i + "@school.edu", i));
        }
        assertEquals(List.of("2", "3", "4"), ids(registry.getStudentsByGpaPercentile(0)));
        assertEquals(List.of("3", "4"), ids(registry.getStudentsByGpaPercentile(50)));
        assertEquals(List.of("4"), ids(registry.getStudentsByGpaPercentile(75)));
        assertTrue(registry.getStudentsByGpaPercentile(100).isEmpty());
    }

    @Test
    void percentileEdgeCases() {
        assertTrue(registry.getStudentsByGpaPercentile(50).isEmpty());
        registry.addStudent(s("1", "A", "a@school.edu", 3.0));
        assertTrue(registry.getStudentsByGpaPercentile(0).isEmpty());
        assertTrue(registry.getStudentsByGpaPercentile(50).isEmpty());
        assertThrows(IllegalArgumentException.class, () -> registry.getStudentsByGpaPercentile(-1));
        assertThrows(IllegalArgumentException.class, () -> registry.getStudentsByGpaPercentile(100.1));
        assertThrows(IllegalArgumentException.class, () -> registry.getStudentsByGpaPercentile(Double.NaN));
    }
}
