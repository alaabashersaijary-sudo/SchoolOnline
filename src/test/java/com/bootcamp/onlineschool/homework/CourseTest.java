package com.bootcamp.onlineschool.homework;

import com.bootcamp.onlineschool.homework.model.Course;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class CourseTest {

    @Test
    void gettersAndSetters() {
        Course c = new Course("C1", "Math", 3);
        assertEquals("C1", c.getCourseId());
        assertEquals("Math", c.getName());
        assertEquals(3, c.getCredits());
        c.setName("Algebra");
        c.setCredits(4);
        c.setCourseId("C9");
        assertEquals("Algebra", c.getName());
        assertEquals(4, c.getCredits());
        assertEquals("C9", c.getCourseId());
    }

    @Test
    void validation() {
        assertThrows(IllegalArgumentException.class, () -> new Course("", "Math", 3));
        assertThrows(IllegalArgumentException.class, () -> new Course("C1", null, 3));
        assertThrows(IllegalArgumentException.class, () -> new Course("C1", "Math", 0));
        assertThrows(IllegalArgumentException.class, () -> new Course("C1", "Math", -1));
    }

    @Test
    void equalsAndHashCodeUseCourseId() {
        Course a = new Course("C1", "Math", 3);
        Course b = new Course("C1", "Different", 5);
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, new Course("C2", "Math", 3));
        assertNotEquals(a, null);
        assertNotEquals(a, "C1");
        Set<Course> set = new HashSet<>(Set.of(a));
        assertFalse(set.add(b));
    }

    @Test
    void toStringContainsFields() {
        String s = new Course("C1", "Math", 3).toString();
        assertTrue(s.contains("C1") && s.contains("Math") && s.contains("3"));
    }
}
