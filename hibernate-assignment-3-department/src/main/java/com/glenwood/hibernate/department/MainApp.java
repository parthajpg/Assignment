package com.glenwood.hibernate.department;

import com.glenwood.hibernate.department.dao.DepartmentDao;
import com.glenwood.hibernate.department.entity.Department;
import com.glenwood.hibernate.department.entity.Employee;
import com.glenwood.hibernate.department.util.HibernateUtil;
import org.hibernate.LazyInitializationException;

public class MainApp {
    public static void main(String[] args) {
        DepartmentDao dao = new DepartmentDao();

        // 1. Employee without department
        Employee empNoDept = new Employee("Solo Worker");
        dao.saveEmployee(empNoDept);
        System.out.println("Saved employee without department: " + empNoDept);

        // 2. Cascade Operations & Department with no employees
        Department hrDept = new Department("Human Resources");
        Department itDept = new Department("Information Technology");

        Employee emp1 = new Employee("Alice IT");
        Employee emp2 = new Employee("Bob IT");

        itDept.addEmployee(emp1);
        itDept.addEmployee(emp2);

        dao.saveDepartment(hrDept); // Department with no employees
        dao.saveDepartment(itDept); // Department with employees (Cascades save)
        
        System.out.println("Saved IT department with employees and HR department without employees.");

        // 3. Transfer employee
        Department fetchedHr = dao.getDepartmentById(hrDept.getId());
        Employee fetchedEmp = dao.getEmployeeById(emp1.getId());
        
        // Remove from IT, add to HR
        Department fetchedIt = dao.getDepartmentWithEmployees(itDept.getId());
        fetchedIt.removeEmployee(fetchedEmp);
        fetchedHr.addEmployee(fetchedEmp);
        
        dao.updateEmployee(fetchedEmp); // Update foreign key
        
        System.out.println("Transferred " + fetchedEmp.getName() + " to " + fetchedHr.getName());

        // 4. Fetch type validation (LAZY)
        Department lazyDept = dao.getDepartmentById(itDept.getId());
        System.out.println("Fetched IT Department (LAZY). Trying to access employees...");
        try {
            System.out.println("Employees size: " + lazyDept.getEmployees().size());
        } catch (LazyInitializationException e) {
            System.out.println("Expected LazyInitializationException caught: " + e.getMessage());
        }
        
        // Use method that initializes
        Department initializedDept = dao.getDepartmentWithEmployees(itDept.getId());
        System.out.println("Initialized IT Department Employees size: " + initializedDept.getEmployees().size());

        // 5. Delete Department
        dao.deleteDepartment(fetchedHr.getId());
        System.out.println("Deleted HR department, checking if its employees are deleted (cascade)");
        Employee checkEmp = dao.getEmployeeById(emp1.getId());
        System.out.println("Employee 1 after HR department deletion: " + checkEmp);

        HibernateUtil.shutdown();
    }
}
