package com.payroll.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.payroll.repository.AttendanceRepository;
import com.payroll.repository.EmployeeRepository;
import com.payroll.repository.PayrollRecordRepository;
import com.payroll.model.PayrollRecord;
import com.payroll.service.PayrollService;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PayrollControllerTest {
    @Mock
    EmployeeRepository employees;
    @Mock
    AttendanceRepository attendance;
    @Mock
    PayrollRecordRepository payrollRecords;

    @Test
    void delegatesPayrollRunAndLookup() {
        YearMonth month = YearMonth.of(2026, 1);
        List<PayrollRecord> records = List.of(new PayrollRecord(1L, month, BigDecimal.TEN));
        when(payrollRecords.findByPayMonthOrderByEmployeeIdAsc("2026-01")).thenReturn(records);
        PayrollController controller = new PayrollController(new PayrollService(employees, attendance, payrollRecords));

        assertThat(controller.run(month)).isSameAs(records);
        assertThat(controller.get(month)).isSameAs(records);
    }
}
