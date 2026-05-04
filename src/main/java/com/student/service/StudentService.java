package com.student.service;

import com.student.model.Student;
import com.student.repository.StudentRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.Period;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public Student save(Student student) {
        validateStudentData(student);
        return studentRepository.save(student);
    }

    private void validateStudentData(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Dữ liệu sinh viên không được để trống.");
        }

        String name = student.getFullName();
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Tên sinh viên không được để trống.");
        }
        if (name.length() < 5 || name.length() > 100) {
            throw new IllegalArgumentException("Tên sinh viên phải từ 5 đến 100 ký tự.");
        }

        if (student.getId() == null) {
            if (studentRepository.existsByStudentCode(student.getStudentCode())) {
                throw new IllegalArgumentException("Mã '" + student.getStudentCode() + "' đã tồn tại trong hệ thống.");
            }
        } else {
            if (studentRepository.existsByStudentNameAndIdNot(student.getStudentCode(), student.getId())) {
                throw new IllegalArgumentException("Mã '" + student.getStudentCode() + "' đã tồn tại trong hệ thống.");
            }
        }

        String address = student.getAddress();
        if (address == null || address.trim().isEmpty()) {
            throw new IllegalArgumentException("Địa chỉ không được để trống.");
        }
        if (address.length() > 200) {
            throw new IllegalArgumentException("Địa chỉ tối đa 200 ký tự.");
        }

        LocalDate birthDate = student.getBirthDate();
        if (birthDate == null) {
            throw new IllegalArgumentException("Ngày sinh không được để trống.");
        }
        int age = Period.between(birthDate, LocalDate.now()).getYears();
        if (age < 6 || age > 25) {
            throw new IllegalArgumentException("Độ tuổi phải từ 6 đến 25 tuổi.");
        }


        Double score = student.getAverageScore();
        if (score == null) {
            throw new IllegalArgumentException("Điểm không được để trống.");
        }
        if (score < 0.0 || score > 10.0) {
            throw new IllegalArgumentException("Điểm phải từ 0.0 đến 10.0");
        }

    }

    public List<Student> getAll () {
        return studentRepository.getAll();
    }

    public List<Student> findStudent(String keyword, String sortBy, String sortDir) {
        return studentRepository.findStudents(keyword, sortBy, sortDir);
    }

    public Optional<Student> getStudentById (Long id) {
        return studentRepository.getStudentById(id);
    }

    public void deleteById(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID sinh viên không hợp lệ để xóa.");
        }
        getStudentById(id);
        studentRepository.deleteById(id);
    }
}
