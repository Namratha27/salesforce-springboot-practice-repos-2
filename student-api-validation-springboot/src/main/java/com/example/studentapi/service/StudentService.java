package com.example.studentapi.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.studentapi.entity.Student;
import com.example.studentapi.exception.ResourceNotFoundException;
import com.example.studentapi.repository.StudentRepository;

@Service
@Transactional
public class StudentService {

	private static final Logger log = LoggerFactory.getLogger(StudentService.class);

	private final StudentRepository studentRepository;

	public StudentService(StudentRepository studentRepository) {
		this.studentRepository = studentRepository;
	}

	public Student createStudent(Student student) {
		log.info("Creating student email={}", student.getEmail());
		student.setId(null);
		normalize(student);
		log.debug("Saving student entity");
		return studentRepository.save(student);
	}

	@Transactional(readOnly = true)
	public Page<Student> findStudents(Pageable pageable) {
		log.info("Finding all students page={} size={} sort={}", pageable.getPageNumber(), pageable.getPageSize(),
				pageable.getSort());
		log.debug("Querying student repository for all rows");
		return studentRepository.findAll(pageable);
	}

	@Transactional(readOnly = true)
	public Student findStudent(Long id) {
		log.info("Finding student id={}", id);
		return studentRepository.findById(id)
			.orElseThrow(() -> new ResourceNotFoundException("Student " + id + " not found"));
	}

	private void normalize(Student student) {
		if (student.getFirstName() != null) {
			student.setFirstName(student.getFirstName().trim());
		}
		if (student.getLastName() != null) {
			student.setLastName(student.getLastName().trim());
		}
		if (student.getEmail() != null) {
			student.setEmail(student.getEmail().trim());
		}
		if (student.getCourse() != null) {
			student.setCourse(student.getCourse().trim());
		}
	}
}
