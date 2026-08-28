package com.rikkei.assistant.controller;

import com.rikkei.assistant.entity.Department;
import com.rikkei.assistant.entity.Employee;
import com.rikkei.assistant.entity.LeaveRequest;
import com.rikkei.assistant.repository.DepartmentRepository;
import com.rikkei.assistant.repository.EmployeeRepository;
import com.rikkei.assistant.repository.LeaveRequestRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class EmployeeController {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final LeaveRequestRepository leaveRequestRepository;

    public EmployeeController(EmployeeRepository employeeRepository,
                              DepartmentRepository departmentRepository,
                              LeaveRequestRepository leaveRequestRepository) {
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
        this.leaveRequestRepository = leaveRequestRepository;
    }

    @GetMapping("/employees")
    public List<Employee> employees() {
        return employeeRepository.findAll();
    }

    @GetMapping("/employees/{id}")
    public Employee employee(@PathVariable Long id) {
        return employeeRepository.findById(id).orElseThrow();
    }

    @GetMapping("/departments")
    public List<Department> departments() {
        return departmentRepository.findAll();
    }

    @GetMapping("/leave-requests")
    public List<LeaveRequest> leaveRequests() {
        return leaveRequestRepository.findAll();
    }
}
