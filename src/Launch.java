

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

import com.elevatelabs.dao.EmployeeDAO;
import com.elevatelabs.daoimpl.EmployeeDAOimpl;
import com.elevatelabs.model.Employee;
import com.elevatelabs.util.DatabaseConfig;


public class Launch {
    
    private static final Scanner scanner = new Scanner(System.in);
    private static final EmployeeDAO employeeDAO = new EmployeeDAOimpl();
    
    public static void main(String[] args) {
        System.out.println("╔════════════════════════════════════════════╗");
        System.out.println("║   EMPLOYEE MANAGEMENT SYSTEM - JDBC        ║");
        System.out.println("╚════════════════════════════════════════════╝");
        System.out.println();
        
        // Test database connection
        DatabaseConfig.testConnection();
        System.out.println();
        
        boolean running = true;
        
        while (running) {
            displayMenu();
            int choice = getIntInput("Enter your choice: ");
            System.out.println();
            
            switch (choice) {
                case 1:
                    addNewEmployee();
                    break;
                case 2:
                    viewAllEmployees();
                    break;
                case 3:
                    viewEmployeeById();
                    break;
                case 4:
                    updateEmployee();
                    break;
                case 5:
                    deleteEmployee();
                    break;
                case 6:
                    running = false;
                    System.out.println("Thank you for using Employee Management System!");
                    break;
                default:
                    System.out.println("Invalid choice! Please try again.");
            }
            
            System.out.println();
        }
        
        scanner.close();
    }
    
    
    private static void displayMenu() {
        System.out.println("┌─────────────────────────────────────────┐");
        System.out.println("│           MAIN MENU                     │");
        System.out.println("├─────────────────────────────────────────┤");
        System.out.println("│  1. Add New Employee                    │");
        System.out.println("│  2. View All Employees                  │");
        System.out.println("│  3. View Employee by ID                 │");
        System.out.println("│  4. Update Employee                     │");
        System.out.println("│  5. Delete Employee                     │");
        System.out.println("│  6. Exit                                │");
        System.out.println("└─────────────────────────────────────────┘");
    }
    
    
    private static void addNewEmployee() {
        System.out.println("═══ ADD NEW EMPLOYEE ═══");
        
        String name = getStringInput("Enter name: ");
        String email = getStringInput("Enter email: ");
        String department = getStringInput("Enter department: ");
        double salary = getDoubleInput("Enter salary: ");
        LocalDate hireDate = getDateInput("Enter hire date (YYYY-MM-DD): ");
        
        Employee employee = new Employee(0, name, email, department, salary, hireDate);
        employeeDAO.addEmployee(employee);
    }
    
    
    private static void viewAllEmployees() {
        System.out.println("═══ ALL EMPLOYEES ═══");
        
        List<Employee> employees = employeeDAO.getAllEmployee();
        
        if (employees.isEmpty()) {
            System.out.println("✗ No employees found in database");
        } else {
            System.out.println("─".repeat(140));
            for (Employee emp : employees) {
                System.out.println(emp);
            }
            System.out.println("─".repeat(140));
            System.out.println("Total: " + employees.size() + " employee(s)");
        }
    }
    
    
    private static void viewEmployeeById() {
        System.out.println("═══ VIEW EMPLOYEE BY ID ═══");
        
        int id = getIntInput("Enter employee ID: ");
        Employee employee = employeeDAO.getEmployee(id);
        
        if (employee != null) {
            System.out.println("─".repeat(140));
            System.out.println(employee);
            System.out.println("─".repeat(140));
        }
    }
    
    
    private static void updateEmployee() {
        System.out.println("═══ UPDATE EMPLOYEE ═══");
        
        int id = getIntInput("Enter employee ID to update: ");
        Employee employee = employeeDAO.getEmployee(id);
        
        if (employee == null) {
            return;
        }
        
        System.out.println("\nCurrent details:");
        System.out.println(employee);
        System.out.println("\nEnter new details (press Enter to keep current value):");
        
        String name = getStringInputOptional("Name [" + employee.getName() + "]: ");
        if (!name.isEmpty()) employee.setName(name);
        
        String email = getStringInputOptional("Email [" + employee.getEmail() + "]: ");
        if (!email.isEmpty()) employee.setEmail(email);
        
        String department = getStringInputOptional("Department [" + employee.getDepartment() + "]: ");
        if (!department.isEmpty()) employee.setDepartment(department);
        
        String salaryStr = getStringInputOptional("Salary [" + employee.getSalary() + "]: ");
        if (!salaryStr.isEmpty()) {
            try {
                employee.setSalary(Double.parseDouble(salaryStr));
            } catch (NumberFormatException e) {
                System.out.println("✗ Invalid salary, keeping current value");
            }
        }
        
        String dateStr = getStringInputOptional("Hire Date [" + employee.getHireDate() + "]: ");
        if (!dateStr.isEmpty()) {
            try {
                employee.setHireDate(LocalDate.parse(dateStr));
            } catch (DateTimeParseException e) {
                System.out.println("✗ Invalid date format, keeping current value");
            }
        }
        
        employeeDAO.updateEmployee(employee);
    }
    
    
    private static void deleteEmployee() {
        System.out.println("═══ DELETE EMPLOYEE ═══");
        
        int id = getIntInput("Enter employee ID to delete: ");
        Employee employee = employeeDAO.getEmployee(id);
        
        if (employee != null) {
            System.out.println("\nEmployee to delete:");
            System.out.println(employee);
            String confirm = getStringInput("\nAre you sure? (yes/no): ");
            
            if (confirm.equalsIgnoreCase("yes")) {
                employeeDAO.deleteEmployee(id);
            } else {
                System.out.println("✗ Deletion cancelled");
            }
        }
    }
    
    // ========== INPUT HELPER METHODS ==========
    
    private static String getStringInput(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
    
    private static String getStringInputOptional(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
    
    private static int getIntInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("✗ Invalid input! Please enter a number.");
            }
        }
    }
    
    private static double getDoubleInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Double.parseDouble(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("✗ Invalid input! Please enter a valid number.");
            }
        }
    }
    
    private static LocalDate getDateInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String dateStr = scanner.nextLine().trim();
                return LocalDate.parse(dateStr);
            } catch (DateTimeParseException e) {
                System.out.println("✗ Invalid date format! Use YYYY-MM-DD (e.g., 2025-01-15)");
            }
        }
    }
}
