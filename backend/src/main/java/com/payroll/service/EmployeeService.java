package com.payroll.service;

import com.payroll.model.Employee;
import com.payroll.repository.AttendanceRepository;
import com.payroll.repository.EmployeeRepository;
import com.payroll.repository.PayrollRecordRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class EmployeeService {
    private final EmployeeRepository employees;
    private final AttendanceRepository attendance;
    private final PayrollRecordRepository payrollRecords;

    public EmployeeService(EmployeeRepository employees, AttendanceRepository attendance,
                           PayrollRecordRepository payrollRecords) {
        this.employees = employees;
        this.attendance = attendance;
        this.payrollRecords = payrollRecords;
    }

    public List<Employee> list(boolean includeArchived) {
        return includeArchived ? employees.findAllByOrderByNameAsc() : employees.findByActiveTrueOrderByNameAsc();
    }

    @Transactional
    public Employee create(String name, String email, String position, BigDecimal monthlySalary) {
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        if (employees.existsByEmail(normalizedEmail)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An employee with this email already exists");
        }
        return employees.save(new Employee(name.trim(), normalizedEmail, position.trim(), monthlySalary));
    }

    @Transactional
    public void remove(long id, boolean hardDelete) {
        Employee employee = employees.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found"));
        if (!hardDelete) {
            employee.archive();
            return;
        }
        if (payrollRecords.existsByEmployeeId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Employee has payslips and cannot be permanently deleted");
        }
        attendance.deleteAllByEmployeeId(id);
        employees.delete(employee);
    }
}
