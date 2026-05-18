package com.example.service;

import com.example.entity.Student;
import com.example.repository.StudentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class StudentService {

    private static final Logger log = LoggerFactory.getLogger(StudentService.class);

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Transactional(readOnly = true)
    public List<Student> getAllStudents() {
        log.info("Fetching all students");
        return studentRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Student getStudentById(Long id) {
        log.info("Fetching student id={}", id);
        return studentRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Student not found id={}", id);
                    return new jakarta.persistence.EntityNotFoundException("Student not found with id: " + id);
                });
    }

    @Transactional(readOnly = true)
    public List<Student> getStudentsByMajor(String major) {
        log.info("Fetching students in major={}", major);
        return studentRepository.findByMajorIgnoreCase(major);
    }

    public Student createStudent(Student student) {
        log.info("Creating student: email={}", student.getEmail());

        if (studentRepository.existsByEmail(student.getEmail())) {
            log.warn("Duplicate email: {}", student.getEmail());
            throw new IllegalArgumentException("Email already registered: " + student.getEmail());
        }

        Student saved = studentRepository.save(student);
        log.debug("Student created id={}", saved.getId());
        return saved;
    }

    public Student updateStudent(Long id, Student updated) {
        log.info("Updating student id={}", id);
        Student existing = getStudentById(id);

        if (!existing.getEmail().equalsIgnoreCase(updated.getEmail())
                && studentRepository.existsByEmail(updated.getEmail())) {
            throw new IllegalArgumentException("Email already registered: " + updated.getEmail());
        }

        existing.setName(updated.getName());
        existing.setEmail(updated.getEmail());
        existing.setAge(updated.getAge());
        existing.setMajor(updated.getMajor());
        existing.setGpa(updated.getGpa());
        existing.setBio(updated.getBio());

        return studentRepository.save(existing);
    }

    public void deleteStudent(Long id) {
        log.info("Deleting student id={}", id);
        Student student = getStudentById(id);
        studentRepository.delete(student);
        log.debug("Student deleted id={}", id);
    }
}
