package com.bootcamp.onlineschool.homework;

import com.bootcamp.onlineschool.homework.model.Course;
import com.bootcamp.onlineschool.homework.model.Student;
import com.bootcamp.onlineschool.homework.model.Teacher;
import com.bootcamp.onlineschool.homework.model.User;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TeacherTest {

    private Teacher teacher() {
        return new Teacher("T1", "Jane Roe", "jane@school.edu", "Math");
    }

    @Test
    void roleAndFields() {
        Teacher t = teacher();
        assertEquals("Teacher", t.getRole());
        assertEquals("Math", t.getDepartment());
        t.setDepartment("Physics");
        assertEquals("Physics", t.getDepartment());
        assertThrows(IllegalArgumentException.class, () -> t.setDepartment(" "));
    }

    @Test
    void assignAndRemoveCourses() {
        Teacher t = teacher();
        assertTrue(t.assignCourse(new Course("C1", "Math", 3)));
        assertFalse(t.assignCourse(new Course("C1", "Math", 3)));
        assertEquals(1, t.getCoursesTaught().size());
        assertTrue(t.removeCourse("C1"));
        assertFalse(t.removeCourse("C1"));
        assertFalse(t.removeCourse(null));
        assertTrue(t.getCoursesTaught().isEmpty());
        assertThrows(IllegalArgumentException.class, () -> t.assignCourse(null));
    }

    @Test
    void polymorphismOverUserList() {
        List<User> users = List.of(
                new Student("S1", "Stu", "stu@school.edu", 20),
                teacher());
        assertEquals(List.of("Student", "Teacher"), users.stream().map(User::getRole).toList());
    }

    @Test
    void teacherAndStudentWithSameIdNotEqual() {
        assertNotEquals(new Student("X", "A", "a@school.edu", 20),
                new Teacher("X", "A", "a@school.edu", "Math"));
    }

    @Test
    void inheritedValidationApplies() {
        assertThrows(IllegalArgumentException.class,
                () -> new Teacher("T1", "Jane", "jane@gmail.com", "Math"));
        assertTrue(teacher().toString().contains("department='Math'"));
    }
}
