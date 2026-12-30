package com.payroll.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.payroll.model.Attendance;
import com.payroll.model.Employee;
import com.payroll.model.PayrollRecord;
import com.payroll.repository.AttendanceRepository;
import com.payroll.repository.EmployeeRepository;
import com.payroll.repository.PayrollRecordRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PayrollServiceTest {
    @Mock
    EmployeeRepository employees;
    @Mock
    AttendanceRepository attendance;
    @Mock
    PayrollRecordRepository payrollRecords;
    @InjectMocks
    PayrollService service;

    @Test
    void runsPayrollAndReturnsRecords() {
        Employee employee = new Employee("Ada", "ada@example.com", "Engineer", BigDecimal.valueOf(3000));
        try {
            java.lang.reflect.Field id = Employee.class.getDeclaredField("id");
            id.setAccessible(true);
            id.set(employee, 1L);
        } catch (ReflectiveOperationException exception) {
            throw new AssertionError(exception);
        }
        YearMonth month = YearMonth.of(2026, 1);
        Attendance present = new Attendance(1L, LocalDate.of(2026, 1, 2), Attendance.Status.PRESENT);
        PayrollRecord record = new PayrollRecord(1L, month, BigDecimal.valueOf(3000));
        when(employees.findByActiveTrueOrderByNameAsc()).thenReturn(List.of(employee));
        when(attendance.findByEmployeeIdAndWorkDateBetween(1L, month.atDay(1), month.atEndOfMonth()))
                .thenReturn(List.of(present));
        when(payrollRecords.findByEmployeeIdAndPayMonth(1L, "2026-01")).thenReturn(Optional.empty());
        when(payrollRecords.save(any(PayrollRecord.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(payrollRecords.findByPayMonthOrderByEmployeeIdAsc("2026-01")).thenReturn(List.of(record));

        assertThat(service.run(month)).containsExactly(record);
    }

    @Test
    void getsExistingPayrollRecords() {
        YearMonth month = YearMonth.of(2026, 2);
        PayrollRecord record = new PayrollRecord(1L, month, BigDecimal.valueOf(1500));
        when(payrollRecords.findByPayMonthOrderByEmployeeIdAsc("2026-02")).thenReturn(List.of(record));

        assertThat(service.get(month)).containsExactly(record);
    }
}
