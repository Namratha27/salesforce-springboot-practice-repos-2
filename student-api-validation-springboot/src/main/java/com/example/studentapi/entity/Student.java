package com.example.studentapi.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
public class Student {

	private Long id;

	@NotNull(message = "firstName is required")
	@Size(min = 2, max = 50, message = "firstName must be between 2 and 50 characters")
	private String firstName;

	@NotNull(message = "lastName is required")
	@Size(min = 2, max = 50, message = "lastName must be between 2 and 50 characters")
	private String lastName;

	@NotNull(message = "email is required")
	@Email(message = "email must be valid")
	private String email;

	@NotNull(message = "course is required")
	@Size(min = 2, max = 50, message = "course must be between 2 and 50 characters")
	private String course;

	public Student() {
	}

	public Student(String firstName, String lastName, String email, String course) {
		this.firstName = firstName;
		this.lastName = lastName;
		this.email = email;
		this.course = course;
	}

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getFirstName() {
		return firstName;
	}

	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}

	public String getLastName() {
		return lastName;
	}

	public void setLastName(String lastName) {
		this.lastName = lastName;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getCourse() {
		return course;
	}

	public void setCourse(String course) {
		this.course = course;
	}
}
