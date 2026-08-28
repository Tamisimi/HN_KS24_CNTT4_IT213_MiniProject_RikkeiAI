package com.rikkei.assistant.repository;

import com.rikkei.assistant.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    Optional<Employee> findByFullNameIgnoreCase(String fullName);
    List<Employee> findByFullNameContainingIgnoreCase(String fullName);
    List<Employee> findByDepartmentId(Long departmentId);
    long countByDepartmentId(Long departmentId);
    Optional<Employee> findByEmployeeCode(String employeeCode);
}
