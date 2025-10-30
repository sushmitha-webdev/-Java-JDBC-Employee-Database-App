package com.elevatelabs.dao;

import com.elevatelabs.model.Employee;
import java.util.List;

public interface EmployeeDAO {
    void addEmployee(Employee e); 
    Employee getEmployee(int id);
    void updateEmployee(Employee e);
    void deleteEmployee(int id);
    List<Employee> getAllEmployee();
}
