package com.student.controller;

import com.student.model.Student;
import com.student.service.StudentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping(value = "/list")
    public String showAll(
            @RequestParam(value = "keyword", required = false, defaultValue = "") String keyword,
            @RequestParam(value = "sortBy", required = false, defaultValue = "studentCode") String sortBy,
            @RequestParam(value = "sortDir", required = false, defaultValue = "asc") String sortDir,
            @RequestParam(value = "page", required = false, defaultValue = "1") int page,
            Model model) {
        
        List<Student> fullList = studentService.findStudent(keyword, sortBy, sortDir);
        
        int size = 5;
        int totalItems = fullList.size();
        int totalPages = (int) Math.ceil((double) totalItems / size);

        if (page < 1) page = 1;
        if (totalPages > 0 && page > totalPages) page = totalPages;
        
        int fromIndex = (page - 1) * size;
        int toIndex = Math.min(fromIndex + size, totalItems);
        
        List<Student> pageContent = new ArrayList<>();
        if (fromIndex < totalItems) {
            pageContent = fullList.subList(fromIndex, toIndex);
        }
        
        model.addAttribute("list", pageContent);
        model.addAttribute("keyword", keyword);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        
        return "list";
    }

    @GetMapping(value = "/detail/{id}")
    public String getStudentById (@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes){
        Optional<Student> student = studentService.getStudentById(id);
        if (student.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Lỗi không tìm thấy id");
            return "redirect:/students/list";
        }
        model.addAttribute("student", student.get());
        return "detail";
    }

    @PostMapping("/update")
    public String updateStudent(@ModelAttribute("student") Student student, RedirectAttributes redirectAttributes) {
        try {
            studentService.save(student);
            redirectAttributes.addFlashAttribute("success", "Cập nhật sinh viên thành công!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/students/detail/" + student.getId();
        }
        return "redirect:/students/list";
    }

    @GetMapping("/delete/{id}")
    public String deleteStudent(@PathVariable("id") Long id) {
        studentService.deleteById(id);
        return "redirect:/students/list";
    }
}
