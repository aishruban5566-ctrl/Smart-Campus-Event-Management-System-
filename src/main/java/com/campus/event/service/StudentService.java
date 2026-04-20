package com.campus.event.service;

import com.campus.event.entity.Student;

public interface StudentService {
    Student registerStudent(Student student);
    Student loginStudent(String email, String password);
    Student getStudentById(Long id);
}
