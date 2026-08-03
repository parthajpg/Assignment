package com.glenwood.hibernate.passport;

import com.glenwood.hibernate.passport.dao.EmployeeDao;
import com.glenwood.hibernate.passport.entity.Employee;
import com.glenwood.hibernate.passport.entity.Passport;
import com.glenwood.hibernate.passport.util.HibernateUtil;

public class MainApp {
    public static void main(String[] args) {
        EmployeeDao employeeDao = new EmployeeDao();

        Employee employee = new Employee("John Doe");
        Passport passport = new Passport("A12345678");

        employee.setPassport(passport);
        passport.setEmployee(employee);

        employeeDao.saveEmployee(employee);
        System.out.println("Saved employee with ID: " + employee.getId());

        Employee fetched = employeeDao.getEmployeeById(employee.getId());
        System.out.println("Fetched employee: " + fetched);
        System.out.println("Fetched passport: " + fetched.getPassport());

        employeeDao.deleteEmployee(employee.getId());
        System.out.println("Deleted employee.");

        HibernateUtil.shutdown();
    }
}
