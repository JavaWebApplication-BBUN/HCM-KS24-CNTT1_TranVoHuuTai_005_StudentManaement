package com.student.repository;

import com.student.model.Student;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.Comparator;

@Repository
public class StudentRepository {
    private static List<Student> studentList = new ArrayList<>();

    private static Long autoIncrementId = 5L;

    public StudentRepository() {
        if (studentList.isEmpty()) {
            studentList.add(new Student(1L, "Nguyen Van A", "STU001",
                    LocalDate.of(2023, 10, 1), "CNTT1" ,8.0, "HCM"));

            studentList.add(new Student(2L, "Nguyen Van B", "STU002",
                    LocalDate.of(2024, 1, 15), "CNTT2", 7.0, "HN"));

            studentList.add(new Student(3L, "Nguyen Van C", "STU003",
                    LocalDate.of(2024, 4, 10),"CNTT1", 5.5, "HCM"));

            studentList.add(new Student(4L, "Nguyen Van D", "STU004",
                    LocalDate.of(2023, 5, 1), "CNTT2", 9.0, "HCM"));

            studentList.add(new Student(5L, "Nguyen Van E", "STU005",
                    LocalDate.of(2024, 5, 1),"CNTT1", 8.8, "DN"));
        }
    }

    public List<Student> getAll() {
        return studentList;
    }

    public List<Student> findStudents(String keyword, String sortBy, String sortDir) {
        Stream<Student> stream = studentList.stream();
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            String lowerKeyword = keyword.toLowerCase().trim();
            stream = stream.filter(p -> 
                (p.getFullName() != null && p.getFullName().toLowerCase().contains(lowerKeyword)) ||
                (p.getStudentCode() != null && p.getStudentCode().toLowerCase().contains(lowerKeyword)) ||
                (p.getClassName() != null && p.getClassName().toLowerCase().contains(lowerKeyword))
            );
        }

        Comparator<Student> comparator = null;
        if ("fullName".equals(sortBy)) {
            comparator = Comparator.comparing(Student::getFullName, String.CASE_INSENSITIVE_ORDER);
        } else if ("studentCode".equals(sortBy)) {
            comparator = Comparator.comparing(Student::getStudentCode, String.CASE_INSENSITIVE_ORDER);
        } else if ("averageScore".equals(sortBy)) {
            comparator = Comparator.comparing(Student::getAverageScore, Comparator.nullsLast(Comparator.naturalOrder()));
        }

        if (comparator != null) {
            if ("desc".equalsIgnoreCase(sortDir)) {
                comparator = comparator.reversed();
            }
            stream = stream.sorted(comparator);
        }

        return stream.collect(Collectors.toList());
    }

    public boolean existsByStudentCode(String studentCode) {
        return studentList.stream()
                .anyMatch(student -> student.getStudentCode().equalsIgnoreCase(studentCode));
    }

    public boolean existsByStudentNameAndIdNot(String studentCode, Long id) {
        return studentList.stream()
                .anyMatch(student -> student.getStudentCode().equalsIgnoreCase(studentCode) && !student.getId().equals(id));
    }

    public Student save(Student student) {
        if (student.getId() == null) {
            autoIncrementId++;
            student.setId(autoIncrementId);
            studentList.add(student);
        } else {
            for (int i = 0; i < studentList.size(); i++) {
                if (studentList.get(i).getId().equals(student.getId())) {
                    studentList.set(i, student);
                    break;
                }
            }
        }
        return student;
    }

    public Optional<Student> getStudentById (Long id){
        return studentList.stream().filter(p->p.getId().equals(id)).findFirst();
    }

     public void deleteById(Long id) {
         studentList.removeIf(student -> student.getId().equals(id));
     }
}
