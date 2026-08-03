package com.glenwood.student.controller;

import com.glenwood.student.dto.StudentRequest;
import com.glenwood.student.dto.StudentResponse;
import com.glenwood.student.service.StudentService;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @PostMapping
    public ResponseEntity<StudentResponse> createStudent(@Valid @RequestBody StudentRequest request) {
        return new ResponseEntity<>(studentService.createStudent(request), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<StudentResponse>> getAllStudents() {
        return ResponseEntity.ok(studentService.getAllStudents());
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudentResponse> getStudentById(@PathVariable Long id) {
        return ResponseEntity.ok(studentService.getStudentById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<StudentResponse> updateStudent(@PathVariable Long id, @Valid @RequestBody StudentRequest request) {
        return ResponseEntity.ok(studentService.updateStudent(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        studentService.deleteStudent(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search/department")
    public ResponseEntity<List<StudentResponse>> searchByDepartment(@RequestParam String department) {
        return ResponseEntity.ok(studentService.searchByDepartment(department));
    }

    @GetMapping("/search/cgpa")
    public ResponseEntity<List<StudentResponse>> searchByCgpaGreaterThan(@RequestParam Double minCgpa) {
        return ResponseEntity.ok(studentService.searchByCgpaGreaterThan(minCgpa));
    }
}
