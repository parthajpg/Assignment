package com.glenwood.student.service.impl;

import com.glenwood.student.dto.StudentRequest;
import com.glenwood.student.dto.StudentResponse;
import com.glenwood.student.entity.Student;
import com.glenwood.student.exception.DuplicateResourceException;
import com.glenwood.student.exception.ResourceNotFoundException;
import com.glenwood.student.repository.StudentRepository;
import com.glenwood.student.service.StudentService;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;

    public StudentServiceImpl(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Override
    public StudentResponse createStudent(StudentRequest request) {
        if (studentRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new DuplicateResourceException("Student with email " + request.getEmail() + " already exists");
        }

        Student student = new Student();
        student.setName(request.getName());
        student.setEmail(request.getEmail());
        student.setPhoneNumber(request.getPhoneNumber());
        student.setDepartment(request.getDepartment());
        student.setYearOfStudy(request.getYearOfStudy());
        student.setCgpa(request.getCgpa());

        Student savedStudent = studentRepository.save(student);
        return mapToResponse(savedStudent);
    }

    @Override
    public List<StudentResponse> getAllStudents() {
        return studentRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public StudentResponse getStudentById(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + id));
        return mapToResponse(student);
    }

    @Override
    public StudentResponse updateStudent(Long id, StudentRequest request) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + id));

        if (!student.getEmail().equals(request.getEmail()) &&
                studentRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new DuplicateResourceException("Student with email " + request.getEmail() + " already exists");
        }

        student.setName(request.getName());
        student.setEmail(request.getEmail());
        student.setPhoneNumber(request.getPhoneNumber());
        student.setDepartment(request.getDepartment());
        student.setYearOfStudy(request.getYearOfStudy());
        student.setCgpa(request.getCgpa());

        Student updatedStudent = studentRepository.save(student);
        return mapToResponse(updatedStudent);
    }

    @Override
    public void deleteStudent(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + id));
        studentRepository.delete(student);
    }

    @Override
    public List<StudentResponse> searchByDepartment(String department) {
        return studentRepository.findByDepartmentIgnoreCase(department).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<StudentResponse> searchByCgpaGreaterThan(Double cgpa) {
        return studentRepository.findByCgpaGreaterThan(cgpa).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private StudentResponse mapToResponse(Student student) {
        StudentResponse response = new StudentResponse();
        response.setStudentId(student.getStudentId());
        response.setName(student.getName());
        response.setEmail(student.getEmail());
        response.setPhoneNumber(student.getPhoneNumber());
        response.setDepartment(student.getDepartment());
        response.setYearOfStudy(student.getYearOfStudy());
        response.setCgpa(student.getCgpa());
        return response;
    }
}
