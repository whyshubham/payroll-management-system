package com.payroll.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.payroll.model.Employee;
import com.payroll.repository.AttendanceRepository;
import com.payroll.repository.EmployeeRepository;
import com.payroll.repository.PayrollRecordRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {
    @Mock
    EmployeeRepository employees;
    @Mock
    AttendanceRepository attendance;
    @Mock
    PayrollRecordRepository payrollRecords;
    @InjectMocks
    EmployeeService service;

    @Test
    void listsActiveOrArchivedEmployees() {
        Employee employee = new Employee("Ada", "ada@example.com", "Engineer", BigDecimal.valueOf(5000));
        when(employees.findByActiveTrueOrderByNameAsc()).thenReturn(List.of(employee));
        when(employees.findAllByOrderByNameAsc()).thenReturn(List.of(employee));

        assertThat(service.list(false)).containsExactly(employee);
        assertThat(service.list(true)).containsExactly(employee);
    }

    @Test
    void createsNormalizedEmployee() {
        Employee saved = new Employee("Ada", "ada@example.com", "Engineer", BigDecimal.valueOf(5000));
        when(employees.existsByEmail("ada@example.com")).thenReturn(false);
        when(employees.save(any(Employee.class))).thenReturn(saved);

        Employee result = service.create(" Ada ", " ADA@Example.com ", " Engineer ", BigDecimal.valueOf(5000));

        assertThat(result).isSameAs(saved);
        verify(employees).save(any(Employee.class));
    }

    @Test
    void rejectsDuplicateEmail() {
        when(employees.existsByEmail("ada@example.com")).thenReturn(true);

        assertThatThrownBy(() -> service.create("Ada", " ADA@example.com ", "Engineer", BigDecimal.ONE))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("exists");
    }

    @Test
    void archivesEmployeeWithoutHardDelete() {
        Employee employee = new Employee("Ada", "ada@example.com", "Engineer", BigDecimal.valueOf(5000));
        when(employees.findById(1L)).thenReturn(Optional.of(employee));

        service.remove(1L, false);

        assertThat(employee.isActive()).isFalse();
    }

    @Test
    void hardDeletesEmployeeOnlyWithoutPayslips() {
        Employee employee = new Employee("Ada", "ada@example.com", "Engineer", BigDecimal.valueOf(5000));
        when(employees.findById(1L)).thenReturn(Optional.of(employee));
        when(payrollRecords.existsByEmployeeId(1L)).thenReturn(false);

        service.remove(1L, true);

        verify(attendance).deleteAllByEmployeeId(1L);
        verify(employees).delete(employee);
    }

    @Test
    void rejectsDeletingEmployeesWithPayslipsOrUnknownIds() {
        Employee employee = new Employee("Ada", "ada@example.com", "Engineer", BigDecimal.valueOf(5000));
        when(employees.findById(1L)).thenReturn(Optional.of(employee));
        when(payrollRecords.existsByEmployeeId(1L)).thenReturn(true);

        assertThatThrownBy(() -> service.remove(1L, true))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("payslips");
        assertThatThrownBy(() -> service.remove(2L, false))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("not found");
    }
}
