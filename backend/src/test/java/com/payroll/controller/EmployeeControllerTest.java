package com.payroll.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.payroll.model.Employee;
import com.payroll.repository.AttendanceRepository;
import com.payroll.repository.EmployeeRepository;
import com.payroll.repository.PayrollRecordRepository;
import com.payroll.service.EmployeeService;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

@ExtendWith(MockitoExtension.class)
class EmployeeControllerTest {
    @Mock
    EmployeeRepository employees;
    @Mock
    AttendanceRepository attendance;
    @Mock
    PayrollRecordRepository payrollRecords;

    @Test
    void listsEmployeesWithRequestedArchiveSetting() {
        List<Employee> employees = List.of(new Employee("Ada", "ada@example.com", "Engineer", BigDecimal.TEN));
        when(this.employees.findAllByOrderByNameAsc()).thenReturn(employees);

        assertThat(controller().list(true)).isSameAs(employees);
    }

    @Test
    void createsEmployeeFromRequest() {
        BigDecimal salary = BigDecimal.valueOf(5000);
        when(employees.existsByEmail("ada@example.com")).thenReturn(false);
        when(employees.save(org.mockito.ArgumentMatchers.any(Employee.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Employee created = controller().create(new EmployeeController.EmployeeRequest(
                "Ada", "ada@example.com", "Engineer", salary));

        assertThat(created.getName()).isEqualTo("Ada");
        assertThat(created.getEmail()).isEqualTo("ada@example.com");
    }

    @Test
    void removesEmployeeAndReturnsNoContent() {
        Employee employee = new Employee("Ada", "ada@example.com", "Engineer", BigDecimal.TEN);
        when(employees.findById(7L)).thenReturn(Optional.of(employee));
        when(payrollRecords.existsByEmployeeId(7L)).thenReturn(false);

        assertThat(controller().remove(7L, true).getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }

    private EmployeeController controller() {
        return new EmployeeController(new EmployeeService(employees, attendance, payrollRecords));
    }
}
