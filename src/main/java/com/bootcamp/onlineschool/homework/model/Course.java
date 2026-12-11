package com.bootcamp.onlineschool.homework.model;

import java.util.Objects;

/**
 * A course a student can enrol in (Exercise 4). Identity is the course id.
 */
public class Course {

    private String courseId;
    private String name;
    private int credits;

    /**
     * @param courseId unique id, must not be blank
     * @param name     course name, must not be blank
     * @param credits  credit value, must be positive
     * @throws IllegalArgumentException if a value is invalid
     */
    public Course(String courseId, String name, int credits) {
        setCourseId(courseId);
        setName(name);
        setCredits(credits);
    }

    public String getCourseId() {
        return courseId;
    }

    public void setCourseId(String courseId) {
        if (courseId == null || courseId.isBlank()) {
            throw new IllegalArgumentException("Course id must not be blank");
        }
        this.courseId = courseId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Course name must not be blank");
        }
        this.name = name;
    }

    public int getCredits() {
        return credits;
    }

    public void setCredits(int credits) {
        if (credits <= 0) {
            throw new IllegalArgumentException("Credits must be positive");
        }
        this.credits = credits;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Course)) return false;
        return courseId.equals(((Course) o).courseId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(courseId);
    }

    @Override
    public String toString() {
        return "Course{courseId='" + courseId + "', name='" + name + "', credits=" + credits + '}';
    }
}
