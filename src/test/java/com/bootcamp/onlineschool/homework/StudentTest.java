package com.bootcamp.onlineschool.homework;

import com.bootcamp.onlineschool.homework.model.Course;
import com.bootcamp.onlineschool.homework.model.Student;
import com.bootcamp.onlineschool.homework.model.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class StudentTest {

    private Student student() {
        return new Student("S1", "John Doe", "john.doe@school.edu", 20);
    }

    // Exercise 1
    @ParameterizedTest
    @ValueSource(ints = {16, 50, 100})
    void validAges(int age) {
        assertEquals(age, new Student("S1", "A", "a@school.edu", age).getAge());
    }

    @ParameterizedTest
    @ValueSource(ints = {15, 101, -5})
    void invalidAges(int age) {
        assertThrows(IllegalArgumentException.class, () -> new Student("S1", "A", "a@school.edu", age));
    }

    @Test
    void ageSetter() {
        Student s = student();
        s.setAge(30);
        assertEquals(30, s.getAge());
        assertThrows(IllegalArgumentException.class, () -> s.setAge(15));
        assertEquals(30, s.getAge());
    }

    @Test
    void toStringIncludesAge() {
        assertTrue(student().toString().contains("age=20"));
    }

    @Test
    void gpaValidation() {
        Student s = student();
        s.setGpa(4.0);
        assertEquals(4.0, s.getGpa());
        assertThrows(IllegalArgumentException.class, () -> s.setGpa(4.1));
        assertThrows(IllegalArgumentException.class, () -> s.setGpa(-0.1));
        assertEquals(3.5, new Student("S2", "B", "b@school.edu", 20, 3.5).getGpa());
    }

    // Exercise 2
    @ParameterizedTest
    @ValueSource(strings = {"student@school.edu", "john.doe@school.edu"})
    void validEmails(String email) {
        assertTrue(User.isValidEmail(email));
        assertEquals(email, new Student("S1", "A", email, 20).getEmail());
    }

    @ParameterizedTest
    @ValueSource(strings = {"student@gmail.com", "student@school.com", "invalid", "", "@school.edu"})
    void invalidEmails(String email) {
        assertFalse(User.isValidEmail(email));
        assertThrows(IllegalArgumentException.class, () -> new Student("S1", "A", email, 20));
    }

    @Test
    void nullEmailInvalid() {
        assertFalse(User.isValidEmail(null));
    }

    // Exercise 4
    @Test
    void enrollAndTotalCredits() {
        Student s = student();
        assertTrue(s.enrollInCourse(new Course("C1", "Math", 3)));
        assertTrue(s.enrollInCourse(new Course("C2", "Physics", 4)));
        assertEquals(2, s.getEnrolledCourses().size());
        assertEquals(7, s.getTotalCredits());
    }

    @Test
    void duplicateEnrollmentPrevented() {
        Student s = student();
        assertTrue(s.enrollInCourse(new Course("C1", "Math", 3)));
        assertFalse(s.enrollInCourse(new Course("C1", "Math", 3)));
        assertEquals(1, s.getEnrolledCourses().size());
        assertEquals(3, s.getTotalCredits());
    }

    @Test
    void dropCourse() {
        Student s = student();
        s.enrollInCourse(new Course("C1", "Math", 3));
        assertTrue(s.dropCourse("C1"));
        assertTrue(s.getEnrolledCourses().isEmpty());
        assertEquals(0, s.getTotalCredits());
    }

    @Test
    void dropNonExistentCourse() {
        Student s = student();
        s.enrollInCourse(new Course("C1", "Math", 3));
        assertFalse(s.dropCourse("NOPE"));
        assertFalse(s.dropCourse(null));
        assertEquals(1, s.getEnrolledCourses().size());
    }

    @Test
    void enrollNullRejected() {
        assertThrows(IllegalArgumentException.class, () -> student().enrollInCourse(null));
    }

    @Test
    void enrolledCoursesIsReadOnly() {
        Student s = student();
        assertThrows(UnsupportedOperationException.class,
                () -> s.getEnrolledCourses().add(new Course("C1", "Math", 3)));
    }

    // Exercise 5
    private final Course c3 = new Course("C1", "Math", 3);
    private final Course c4 = new Course("C2", "Physics", 4);

    @Test
    void perfectGpa() {
        Student s = student();
        assertEquals(4.0, s.calculateGpa(Map.of(c3, "A", c4, "A")), 1e-9);
        assertEquals(4.0, s.getGpa(), 1e-9);
    }

    @Test
    void mixedGradesWeightedByCredits() {
        Student s = student();
        // (4*3 + 2*4) / 7
        assertEquals(20.0 / 7, s.calculateGpa(Map.of(c3, "A", c4, "C")), 1e-9);
        assertEquals(20.0 / 7, s.getGpa(), 1e-9);
    }

    @Test
    void allLetterGradesMapped() {
        Student s = student();
        Map<Course, String> grades = new HashMap<>();
        String[] letters = {"A", "B", "C", "D", "F"};
        double[] expected = {4, 3, 2, 1, 0};
        for (int i = 0; i < letters.length; i++) {
            grades.clear();
            grades.put(new Course("X" + i, "X", 1), letters[i]);
            assertEquals(expected[i], s.calculateGpa(grades), 1e-9);
        }
    }

    @Test
    void invalidGradesIgnored() {
        Student s = student();
        Map<Course, String> grades = new HashMap<>();
        grades.put(c3, "A");
        grades.put(c4, "Z");
        grades.put(new Course("C3", "Art", 2), null);
        assertEquals(4.0, s.calculateGpa(grades), 1e-9);
    }

    @Test
    void onlyInvalidGradesGivesZero() {
        assertEquals(0.0, student().calculateGpa(Map.of(c3, "?")));
    }

    @Test
    void lowercaseGradeAccepted() {
        assertEquals(3.0, student().calculateGpa(Map.of(c3, " b ")), 1e-9);
    }

    @Test
    void emptyOrNullMapGivesZeroAndResetsGpa() {
        Student s = new Student("S1", "A", "a@school.edu", 20, 3.9);
        assertEquals(0.0, s.calculateGpa(new HashMap<>()));
        assertEquals(0.0, s.getGpa());
        assertEquals(0.0, s.calculateGpa(null));
    }

    @Test
    void differentCreditValues() {
        Student s = student();
        Course big = new Course("B", "Big", 10);
        Course small = new Course("S", "Small", 1);
        assertEquals(40.0 / 11, s.calculateGpa(Map.of(big, "A", small, "F")), 1e-9);
    }

    // Exercise 7
    @Test
    void roleAndPolymorphism() {
        User u = student();
        assertEquals("Student", u.getRole());
        assertTrue(u.toString().startsWith("Student{"));
    }

    @Test
    void equalityById() {
        assertEquals(student(), new Student("S1", "Other", "other@school.edu", 30));
        assertNotEquals(student(), new Student("S2", "John Doe", "john.doe@school.edu", 20));
        assertEquals(student().hashCode(), new Student("S1", "X", "x@school.edu", 30).hashCode());
    }

    @Test
    void blankIdOrNameRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Student(" ", "A", "a@school.edu", 20));
        assertThrows(IllegalArgumentException.class, () -> new Student("S1", null, "a@school.edu", 20));
    }
}
