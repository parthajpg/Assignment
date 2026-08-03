package com.glenwood.student.repository;

import com.glenwood.student.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByEmail(String email);
    List<Student> findByDepartmentIgnoreCase(String department);
    List<Student> findByCgpaGreaterThan(Double cgpa);
}
