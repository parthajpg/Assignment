package com.glenwood.hibernate.student;

import com.glenwood.hibernate.student.dao.StudentDao;
import com.glenwood.hibernate.student.entity.Student;
import com.glenwood.hibernate.student.util.HibernateUtil;

import java.util.List;

public class MainApp {
    public static void main(String[] args) {
        StudentDao studentDao = new StudentDao();

        Student student1 = new Student("Alice", "alice@example.com", "Computer Science");
        Student student2 = new Student("Bob", "bob@example.com", "Mathematics");

        studentDao.insertStudent(student1);
        studentDao.insertStudent(student2);

        List<Student> students = studentDao.getAllStudents();
        students.forEach(System.out::println);

        student1.setCourse("Data Science");
        studentDao.updateStudent(student1);

        Student fetched = studentDao.getStudentById(student1.getId());
        System.out.println("Updated student: " + fetched);

        studentDao.deleteStudent(student2.getId());

        students = studentDao.getAllStudents();
        System.out.println("After deletion:");
        students.forEach(System.out::println);

        HibernateUtil.shutdown();
    }
}
