package com.bootcamp.onlineschool.homework.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A teacher: a {@link User} with a department and the courses they teach (Exercise 7).
 */
public class Teacher extends User {

    private String department;
    private final List<Course> coursesTaught = new ArrayList<>();

    /**
     * @param department must not be blank
     * @throws IllegalArgumentException if any value is invalid
     */
    public Teacher(String id, String name, String email, String department) {
        super(id, name, email);
        setDepartment(department);
    }

    @Override
    public String getRole() {
        return "Teacher";
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        if (department == null || department.isBlank()) {
            throw new IllegalArgumentException("Department must not be blank");
        }
        this.department = department;
    }

    /**
     * Assigns a course to this teacher.
     *
     * @return true if added, false if already assigned
     * @throws IllegalArgumentException if course is null
     */
    public boolean assignCourse(Course course) {
        if (course == null) {
            throw new IllegalArgumentException("Course must not be null");
        }
        if (coursesTaught.contains(course)) {
            return false;
        }
        return coursesTaught.add(course);
    }

    /**
     * Removes a course by id.
     *
     * @return true if a course was removed
     */
    public boolean removeCourse(String courseId) {
        return courseId != null && coursesTaught.removeIf(c -> c.getCourseId().equals(courseId));
    }

    /** @return an unmodifiable view of the courses taught */
    public List<Course> getCoursesTaught() {
        return Collections.unmodifiableList(coursesTaught);
    }

    @Override
    public String toString() {
        return "Teacher{id='" + getId() + "', name='" + getName() + "', email='" + getEmail()
                + "', department='" + department + "', courses=" + coursesTaught.size() + '}';
    }
}
