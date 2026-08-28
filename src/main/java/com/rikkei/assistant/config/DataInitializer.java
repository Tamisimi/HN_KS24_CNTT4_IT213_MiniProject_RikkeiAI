package com.rikkei.assistant.config;

import com.rikkei.assistant.entity.Department;
import com.rikkei.assistant.entity.Employee;
import com.rikkei.assistant.entity.LeaveRequest;
import com.rikkei.assistant.repository.DepartmentRepository;
import com.rikkei.assistant.repository.EmployeeRepository;
import com.rikkei.assistant.repository.LeaveRequestRepository;
import com.rikkei.assistant.service.DocumentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;
    private final LeaveRequestRepository leaveRequestRepository;
    private final DocumentService documentService;

    public DataInitializer(DepartmentRepository departmentRepository,
                           EmployeeRepository employeeRepository,
                           LeaveRequestRepository leaveRequestRepository,
                           DocumentService documentService) {
        this.departmentRepository = departmentRepository;
        this.employeeRepository = employeeRepository;
        this.leaveRequestRepository = leaveRequestRepository;
        this.documentService = documentService;
    }

    @Override
    public void run(String... args) {
        if (departmentRepository.count() == 0) {
            Department it = departmentRepository.save(Department.builder()
                    .name("IT").description("Phòng Công nghệ thông tin").build());
            Department hr = departmentRepository.save(Department.builder()
                    .name("HR").description("Phòng Nhân sự").build());
            departmentRepository.save(Department.builder()
                    .name("Marketing").description("Phòng Marketing").build());
            departmentRepository.save(Department.builder()
                    .name("Accounting").description("Phòng Kế toán").build());

            Employee an = employeeRepository.save(Employee.builder()
                    .employeeCode("NV001").fullName("Nguyễn Văn An")
                    .email("an@example.com").phone("0900000001")
                    .departmentId(it.getId()).position("Java Developer")
                    .salary(new BigDecimal("25000000")).status("ACTIVE").build());

            employeeRepository.save(Employee.builder()
                    .employeeCode("NV002").fullName("Trần Thị Bình")
                    .email("binh@example.com").phone("0900000002")
                    .departmentId(hr.getId()).position("HR Specialist")
                    .salary(new BigDecimal("20000000")).status("ACTIVE").build());

            employeeRepository.save(Employee.builder()
                    .employeeCode("NV003").fullName("Lê Văn Cường")
                    .email("cuong@example.com").phone("0900000003")
                    .departmentId(it.getId()).position("Backend Developer")
                    .salary(new BigDecimal("22000000")).status("ACTIVE").build());

            leaveRequestRepository.saveAll(List.of(
                    LeaveRequest.builder().employeeId(an.getId())
                            .startDate(LocalDate.of(2026, 3, 10)).endDate(LocalDate.of(2026, 3, 12))
                            .reason("Việc gia đình").status("APPROVED").build(),
                    LeaveRequest.builder().employeeId(an.getId())
                            .startDate(LocalDate.of(2026, 7, 1)).endDate(LocalDate.of(2026, 7, 2))
                            .reason("Nghỉ phép năm").status("APPROVED").build()
            ));
            log.info("Seeded departments, employees, leave requests");
        }

        if (documentService.isVectorStoreEmpty()) {
            try {
                log.info("Vector store empty — ingesting default handbook PDF...");
                documentService.ingestDefault();
            } catch (Exception e) {
                log.warn("Auto-ingest skipped: {}", e.getMessage());
            }
        }
    }
}
