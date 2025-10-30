package com.elevatelabs.daoimpl;


import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.elevatelabs.dao.EmployeeDAO;
import com.elevatelabs.model.Employee;
import com.elevatelabs.util.DatabaseConfig;

public class EmployeeDAOimpl implements EmployeeDAO {
    
    // SQL Query Constants
    private static final String INSERT_EMPLOYEE = 
        "INSERT INTO employees (name, email, department, salary, hire_date) VALUES (?, ?, ?, ?, ?)";
    
    private static final String SELECT_EMPLOYEE_BY_ID = 
        "SELECT * FROM employees WHERE id = ?";
    
    private static final String UPDATE_EMPLOYEE = 
        "UPDATE employees SET name = ?, email = ?, department = ?, salary = ?, hire_date = ? WHERE id = ?";
    
    private static final String DELETE_EMPLOYEE = 
        "DELETE FROM employees WHERE id = ?";
    
    private static final String SELECT_ALL_EMPLOYEES = 
        "SELECT * FROM employees ORDER BY id";
    
    
    @Override
    public void addEmployee(Employee e) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            pstmt = conn.prepareStatement(INSERT_EMPLOYEE, Statement.RETURN_GENERATED_KEYS);
            
            // Set parameters
            pstmt.setString(1, e.getName());
            pstmt.setString(2, e.getEmail());
            pstmt.setString(3, e.getDepartment());
            pstmt.setDouble(4, e.getSalary());
            pstmt.setDate(5, Date.valueOf(e.getHireDate()));
            
            // Execute insertion
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) 
            {
                // Retrieve generated ID
                rs = pstmt.getGeneratedKeys();
                if (rs.next()) 
                {
                    e.setId(rs.getInt(1));
                }
                System.out.println("Employee added successfully! (ID: " + e.getId() + ")");
            } 
            else 
            {
                System.out.println("Failed to add employee");
            }
            
        } 
        catch (SQLException ex)
        {
            System.err.println("Error adding employee: " + ex.getMessage());
            ex.printStackTrace();
        } finally 
        {
            closeResources(conn, pstmt, rs);
        }
    }
    
    
    @Override
    public Employee getEmployee(int id) 
    {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Employee employee = null;
        
        try 
        {
            conn = DatabaseConfig.getConnection();
            pstmt = conn.prepareStatement(SELECT_EMPLOYEE_BY_ID);
            pstmt.setInt(1, id);
            
            rs = pstmt.executeQuery();
            
            if (rs.next()) 
            {
                employee = extractEmployeeFromResultSet(rs);
                System.out.println("Employee found (ID: " + id + ")");
            } else 
            {
                System.out.println("No employee found with ID: " + id);
            }
            
        } 
        catch (SQLException ex) 
        {
            System.err.println("Error retrieving employee: " + ex.getMessage());
            ex.printStackTrace();
        } 
        finally
        {
            closeResources(conn, pstmt, rs);
        }
        
        return employee;
    }
    
    
    @Override
    public void updateEmployee(Employee e) 
    {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            pstmt = conn.prepareStatement(UPDATE_EMPLOYEE);
            
            // Set parameters
            pstmt.setString(1, e.getName());
            pstmt.setString(2, e.getEmail());
            pstmt.setString(3, e.getDepartment());
            pstmt.setDouble(4, e.getSalary());
            pstmt.setDate(5, Date.valueOf(e.getHireDate()));
            pstmt.setInt(6, e.getId());
            
            // Execute update
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) 
            {
                System.out.println("Employee updated successfully (ID: " + e.getId() + ")");
            } 
            else 
            {
                System.out.println("No employee found with ID: " + e.getId());
            }
            
        } 
        catch (SQLException ex) 
        {
            System.err.println("Error updating employee: " + ex.getMessage());
            ex.printStackTrace();
        } 
        finally 
        {
            closeResources(conn, pstmt, null);
        }
    }
    
    
    @Override
    public void deleteEmployee(int id) 
    {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            pstmt = conn.prepareStatement(DELETE_EMPLOYEE);
            pstmt.setInt(1, id);
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) 
            {
                System.out.println("Employee deleted successfully (ID: " + id + ")");
            } 
            else 
            {
                System.out.println("No employee found with ID: " + id);
            }
            
        } 
        catch (SQLException ex) 
        {
            System.err.println("Error deleting employee: " + ex.getMessage());
            ex.printStackTrace();
        } 
        finally 
        {
            closeResources(conn, pstmt, null);
        }
    }
    
    
    @Override
    public List<Employee> getAllEmployee() 
    {
        List<Employee> employees = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            pstmt = conn.prepareStatement(SELECT_ALL_EMPLOYEES);
            rs = pstmt.executeQuery();
            
            while (rs.next()) 
            {
                Employee emp = extractEmployeeFromResultSet(rs);
                employees.add(emp);
            }
            
            System.out.println("Retrieved " + employees.size() + " employee(s)");
            
        } 
        catch (SQLException ex) 
        {
            System.err.println("Error retrieving employees: " + ex.getMessage());
            ex.printStackTrace();
        } 
        finally 
        {
            closeResources(conn, pstmt, rs);
        }
        
        return employees;
    }
    
    
    private Employee extractEmployeeFromResultSet(ResultSet rs) throws SQLException 
    {
        int id = rs.getInt("id");
        String name = rs.getString("name");
        String email = rs.getString("email");
        String department = rs.getString("department");
        double salary = rs.getDouble("salary");
        LocalDate hireDate = rs.getDate("hire_date").toLocalDate();
        
        return new Employee(id, name, email, department, salary, hireDate);
    }
    
    
    private void closeResources(Connection conn, PreparedStatement pstmt, ResultSet rs) 
    {
        try 
        {
            if (rs != null) rs.close();
            if (pstmt != null) pstmt.close();
            if (conn != null) conn.close();
        } 
        catch (SQLException e) {
            System.err.println("Error closing resources: " + e.getMessage());
        }
    }
}
