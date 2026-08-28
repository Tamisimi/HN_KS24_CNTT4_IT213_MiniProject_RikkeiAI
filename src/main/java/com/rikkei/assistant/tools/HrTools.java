package com.rikkei.assistant.tools;

import com.rikkei.assistant.entity.Department;
import com.rikkei.assistant.entity.Employee;
import com.rikkei.assistant.entity.LeaveRequest;
import com.rikkei.assistant.repository.DepartmentRepository;
import com.rikkei.assistant.repository.EmployeeRepository;
import com.rikkei.assistant.repository.LeaveRequestRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class HrTools {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final LeaveRequestRepository leaveRequestRepository;

    public HrTools(EmployeeRepository employeeRepository,
                   DepartmentRepository departmentRepository,
                   LeaveRequestRepository leaveRequestRepository) {
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
        this.leaveRequestRepository = leaveRequestRepository;
    }

    @Tool(description = "Tìm thông tin nhân viên theo họ tên. Chỉ dùng khi hỏi thông tin nhân viên cụ thể.")
    public String searchEmployee(@ToolParam(description = "Họ và tên nhân viên") String fullName) {
        List<Employee> list = employeeRepository.findByFullNameContainingIgnoreCase(fullName);
        if (list.isEmpty()) return "Không tìm thấy nhân viên: " + fullName;
        return list.stream().map(this::formatEmployee).collect(Collectors.joining("\n"));
    }

    @Tool(description = "Tìm thông tin phòng ban theo tên phòng ban (IT, HR, Marketing, Accounting...).")
    public String searchDepartment(@ToolParam(description = "Tên phòng ban") String name) {
        return departmentRepository.findByNameIgnoreCase(name)
                .map(d -> "Phòng ban: " + d.getName() + " | Mô tả: " + d.getDescription() + " | ID: " + d.getId())
                .orElse("Không tìm thấy phòng ban: " + name);
    }

    @Tool(description = "Đếm số lượng nhân viên trong một phòng ban theo tên phòng ban.")
    public String countEmployeesByDepartment(@ToolParam(description = "Tên phòng ban") String departmentName) {
        return departmentRepository.findByNameIgnoreCase(departmentName)
                .map(d -> {
                    long c = employeeRepository.countByDepartmentId(d.getId());
                    return "Phòng " + d.getName() + " có " + c + " nhân viên.";
                })
                .orElse("Không tìm thấy phòng ban: " + departmentName);
    }

    @Tool(description = "Tìm các đơn nghỉ phép của một nhân viên theo họ tên.")
    public String findLeaveRequests(@ToolParam(description = "Họ và tên nhân viên") String employeeName) {
        List<Employee> emps = employeeRepository.findByFullNameContainingIgnoreCase(employeeName);
        if (emps.isEmpty()) return "Không tìm thấy nhân viên: " + employeeName;
        StringBuilder sb = new StringBuilder();
        for (Employee e : emps) {
            List<LeaveRequest> leaves = leaveRequestRepository.findByEmployeeId(e.getId());
            sb.append("Nhân viên ").append(e.getFullName()).append(" (").append(e.getEmployeeCode()).append("):\n");
            if (leaves.isEmpty()) sb.append("  - Chưa có đơn nghỉ phép.\n");
            else for (LeaveRequest lr : leaves) {
                sb.append("  - ").append(lr.getStartDate()).append(" → ").append(lr.getEndDate())
                        .append(" | ").append(lr.getReason()).append(" | status=").append(lr.getStatus()).append("\n");
            }
        }
        return sb.toString();
    }

    @Tool(description = "Tìm danh sách nhân viên thuộc một phòng ban theo tên phòng ban.")
    public String findEmployeesByDepartment(@ToolParam(description = "Tên phòng ban") String departmentName) {
        return departmentRepository.findByNameIgnoreCase(departmentName)
                .map(d -> {
                    List<Employee> list = employeeRepository.findByDepartmentId(d.getId());
                    if (list.isEmpty()) return "Phòng " + d.getName() + " chưa có nhân viên.";
                    return "Danh sách NV phòng " + d.getName() + ":\n"
                            + list.stream().map(this::formatEmployee).collect(Collectors.joining("\n"));
                })
                .orElse("Không tìm thấy phòng ban: " + departmentName);
    }

    private String formatEmployee(Employee e) {
        String dept = departmentRepository.findById(e.getDepartmentId()).map(Department::getName).orElse("N/A");
        return String.format("- [%s] %s | email=%s | phone=%s | dept=%s | position=%s | status=%s",
                e.getEmployeeCode(), e.getFullName(), e.getEmail(), e.getPhone(),
                dept, e.getPosition(), e.getStatus());
    }
}
