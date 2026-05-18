package com.example.controller;

import com.example.entity.Student;
import com.example.service.StudentService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/students")
public class StudentController {

    private static final Logger log = LoggerFactory.getLogger(StudentController.class);

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    // POST /students
    @PostMapping
    public ResponseEntity<Student> createStudent(@Valid @RequestBody Student student) {
        log.info("POST /students");
        return ResponseEntity.status(HttpStatus.CREATED).body(studentService.createStudent(student));
    }

    // GET /students  OR  /students?major=ComputerScience
    @GetMapping
    public ResponseEntity<List<Student>> getStudents(
            @RequestParam(required = false) String major) {

        log.info("GET /students major={}", major);
        List<Student> result = (major != null && !major.isBlank())
                ? studentService.getStudentsByMajor(major)
                : studentService.getAllStudents();
        return ResponseEntity.ok(result);
    }

    // GET /students/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Student> getStudent(@PathVariable Long id) {
        log.info("GET /students/{}", id);
        return ResponseEntity.ok(studentService.getStudentById(id));
    }

    // PUT /students/{id}
    @PutMapping("/{id}")
    public ResponseEntity<Student> updateStudent(
            @PathVariable Long id, @Valid @RequestBody Student student) {

        log.info("PUT /students/{}", id);
        return ResponseEntity.ok(studentService.updateStudent(id, student));
    }

    // DELETE /students/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        log.info("DELETE /students/{}", id);
        studentService.deleteStudent(id);
        return ResponseEntity.noContent().build();
    }
}
