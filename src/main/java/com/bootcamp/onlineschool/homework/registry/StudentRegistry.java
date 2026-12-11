package com.bootcamp.onlineschool.homework.registry;

import com.bootcamp.onlineschool.homework.comparator.StudentGpaNameComparator;
import com.bootcamp.onlineschool.homework.comparator.StudentNameComparator;
import com.bootcamp.onlineschool.homework.model.Student;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * In-memory registry of students keyed by student id.
 */
public class StudentRegistry {

    private final Map<String, Student> students = new LinkedHashMap<>();

    /**
     * Adds a student.
     *
     * @return true if added, false if a student with that id already exists
     * @throws IllegalArgumentException if student is null
     */
    public boolean addStudent(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student must not be null");
        }
        return students.putIfAbsent(student.getId(), student) == null;
    }

    /** @return true if a student with that id was removed */
    public boolean removeStudent(String id) {
        return id != null && students.remove(id) != null;
    }

    /** @return the student with that id, or null */
    public Student getStudent(String id) {
        return id == null ? null : students.get(id);
    }

    public int size() {
        return students.size();
    }

    /** @return a copy of all students in insertion order */
    public List<Student> getAllStudents() {
        return new ArrayList<>(students.values());
    }

    // ---- Exercise 3 ----

    /**
     * Finds a student by e-mail, ignoring case and surrounding whitespace.
     *
     * @return the student, or null if not found or the email is null/blank
     */
    public Student findStudentByEmail(String email) {
        if (email == null || email.isBlank()) {
            return null;
        }
        String wanted = email.trim();
        for (Student s : students.values()) {
            if (s.getEmail().equalsIgnoreCase(wanted)) {
                return s;
            }
        }
        return null;
    }

    // ---- Exercise 6 ----

    /**
     * @return students whose GPA is within [min, max] (inclusive); empty if min &gt; max
     */
    public List<Student> findStudentsByGpaRange(double min, double max) {
        if (min > max) {
            return new ArrayList<>();
        }
        return students.values().stream()
                .filter(s -> s.getGpa() >= min && s.getGpa() <= max)
                .toList();
    }

    /**
     * @param domain e-mail domain, with or without a leading "@"; compared case-insensitively
     * @return matching students; empty if domain is null/blank
     */
    public List<Student> findStudentsByEmailDomain(String domain) {
        if (domain == null || domain.isBlank()) {
            return new ArrayList<>();
        }
        String suffix = "@" + (domain.trim().startsWith("@") ? domain.trim().substring(1) : domain.trim());
        return students.values().stream()
                .filter(s -> s.getEmail().toLowerCase().endsWith(suffix.toLowerCase()))
                .toList();
    }

    // ---- Exercise 8 ----

    /** @return students sorted by name (case-insensitive) */
    public List<Student> getStudentsSortedByName() {
        return getAllStudentsSorted(new StudentNameComparator());
    }

    /** @return students sorted by GPA descending, then name */
    public List<Student> getStudentsSortedByGpa() {
        return getAllStudentsSorted(new StudentGpaNameComparator());
    }

    /**
     * @param comparator ordering to use
     * @return a new sorted list
     * @throws IllegalArgumentException if comparator is null
     */
    public List<Student> getAllStudentsSorted(Comparator<Student> comparator) {
        if (comparator == null) {
            throw new IllegalArgumentException("Comparator must not be null");
        }
        List<Student> copy = getAllStudents();
        copy.sort(comparator);
        return copy;
    }

    // ---- Exercise 9 ----

    /**
     * Counts students per letter band: A (3.7-4.0), B (2.7-3.69), C (1.7-2.69), D (1.0-1.69), F (below 1.0).
     * Every band is present in the result, in order A to F.
     */
    public Map<String, Integer> getGpaDistribution() {
        Map<String, Integer> result = new LinkedHashMap<>();
        for (String band : List.of("A", "B", "C", "D", "F")) {
            result.put(band, 0);
        }
        students.values().forEach(s -> result.merge(bandOf(s.getGpa()), 1, Integer::sum));
        return result;
    }

    private static String bandOf(double gpa) {
        if (gpa >= 3.7) return "A";
        if (gpa >= 2.7) return "B";
        if (gpa >= 1.7) return "C";
        if (gpa >= 1.0) return "D";
        return "F";
    }

    /**
     * @return the top n students by GPA (ties broken by name); empty if n &lt;= 0;
     * all students if n exceeds the registry size
     */
    public List<Student> getTopStudents(int n) {
        if (n <= 0) {
            return new ArrayList<>();
        }
        return students.values().stream()
                .sorted(new StudentGpaNameComparator())
                .limit(n)
                .toList();
    }

    /**
     * Returns students whose GPA is strictly above the GPA found at the given percentile
     * (nearest-rank method). 0 gives everyone above the lowest GPA; 100 gives nobody.
     *
     * @param percentile 0 to 100
     * @throws IllegalArgumentException if percentile is outside 0-100
     */
    public List<Student> getStudentsByGpaPercentile(double percentile) {
        if (Double.isNaN(percentile) || percentile < 0 || percentile > 100) {
            throw new IllegalArgumentException("Percentile must be between 0 and 100: " + percentile);
        }
        if (students.isEmpty()) {
            return new ArrayList<>();
        }
        double[] sorted = students.values().stream().mapToDouble(Student::getGpa).sorted().toArray();
        int rank = Math.max(1, (int) Math.ceil(percentile / 100.0 * sorted.length));
        double threshold = sorted[rank - 1];
        return students.values().stream().filter(s -> s.getGpa() > threshold).toList();
    }
}
