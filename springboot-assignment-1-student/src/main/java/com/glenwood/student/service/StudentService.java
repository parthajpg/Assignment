package com.glenwood.student.service;

import com.glenwood.student.dto.StudentRequest;
import com.glenwood.student.dto.StudentResponse;

import java.util.List;

public interface StudentService {
    StudentResponse createStudent(StudentRequest request);
    List<StudentResponse> getAllStudents();
    StudentResponse getStudentById(Long id);
    StudentResponse updateStudent(Long id, StudentRequest request);
    void deleteStudent(Long id);
    List<StudentResponse> searchByDepartment(String department);
    List<StudentResponse> searchByCgpaGreaterThan(Double cgpa);
}
