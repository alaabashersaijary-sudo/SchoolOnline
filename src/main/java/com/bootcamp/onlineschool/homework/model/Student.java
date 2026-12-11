package com.bootcamp.onlineschool.homework.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * A student: a {@link User} with an age, a GPA and enrolled courses (Exercises 1, 4, 5, 7).
 */
public class Student extends User {

    public static final int MIN_AGE = 16;
    public static final int MAX_AGE = 100;

    private int age;
    private double gpa;
    private final List<Course> enrolledCourses = new ArrayList<>();

    /**
     * Creates a student with GPA 0.0.
     *
     * @throws IllegalArgumentException if any value is invalid
     */
    public Student(String id, String name, String email, int age) {
        this(id, name, email, age, 0.0);
    }

    /**
     * Creates a student with an initial GPA.
     *
     * @param gpa value between 0.0 and 4.0
     * @throws IllegalArgumentException if any value is invalid
     */
    public Student(String id, String name, String email, int age, double gpa) {
        super(id, name, email);
        setAge(age);
        setGpa(gpa);
    }

    @Override
    public String getRole() {
        return "Student";
    }

    public int getAge() {
        return age;
    }

    /**
     * @param age must be between {@value #MIN_AGE} and {@value #MAX_AGE}
     * @throws IllegalArgumentException if out of range
     */
    public void setAge(int age) {
        if (age < MIN_AGE || age > MAX_AGE) {
            throw new IllegalArgumentException("Age must be between " + MIN_AGE + " and " + MAX_AGE + ": " + age);
        }
        this.age = age;
    }

    public double getGpa() {
        return gpa;
    }

    /**
     * @param gpa must be between 0.0 and 4.0
     * @throws IllegalArgumentException if out of range or NaN
     */
    public void setGpa(double gpa) {
        if (Double.isNaN(gpa) || gpa < 0.0 || gpa > 4.0) {
            throw new IllegalArgumentException("GPA must be between 0.0 and 4.0: " + gpa);
        }
        this.gpa = gpa;
    }

    /**
     * Enrols the student in a course.
     *
     * @return true if enrolled, false if already enrolled
     * @throws IllegalArgumentException if course is null
     */
    public boolean enrollInCourse(Course course) {
        if (course == null) {
            throw new IllegalArgumentException("Course must not be null");
        }
        if (enrolledCourses.contains(course)) {
            return false;
        }
        return enrolledCourses.add(course);
    }

    /**
     * Drops a course by id.
     *
     * @return true if a course was removed, false if none matched
     */
    public boolean dropCourse(String courseId) {
        return courseId != null && enrolledCourses.removeIf(c -> c.getCourseId().equals(courseId));
    }

    /** @return an unmodifiable view of the enrolled courses */
    public List<Course> getEnrolledCourses() {
        return Collections.unmodifiableList(enrolledCourses);
    }

    /** @return sum of the credits of all enrolled courses */
    public int getTotalCredits() {
        return enrolledCourses.stream().mapToInt(Course::getCredits).sum();
    }

    /**
     * Calculates the credit-weighted GPA (A=4, B=3, C=2, D=1, F=0) and stores it as this student's GPA.
     * Entries with a null course or an invalid/null grade are ignored. Grades are case-insensitive.
     * An empty map (or one with no valid entries) gives 0.0.
     *
     * @param grades course to letter grade
     * @return the calculated GPA
     */
    public double calculateGpa(Map<Course, String> grades) {
        double points = 0;
        int credits = 0;
        if (grades != null) {
            for (Map.Entry<Course, String> e : grades.entrySet()) {
                Double value = gradeValue(e.getValue());
                if (e.getKey() == null || value == null) {
                    continue;
                }
                points += value * e.getKey().getCredits();
                credits += e.getKey().getCredits();
            }
        }
        double result = credits == 0 ? 0.0 : points / credits;
        setGpa(result);
        return result;
    }

    private static Double gradeValue(String grade) {
        if (grade == null) {
            return null;
        }
        return switch (grade.trim().toUpperCase()) {
            case "A" -> 4.0;
            case "B" -> 3.0;
            case "C" -> 2.0;
            case "D" -> 1.0;
            case "F" -> 0.0;
            default -> null;
        };
    }

    @Override
    public String toString() {
        return "Student{id='" + getId() + "', name='" + getName() + "', email='" + getEmail()
                + "', age=" + age + ", gpa=" + gpa + ", courses=" + enrolledCourses.size() + '}';
    }
}
