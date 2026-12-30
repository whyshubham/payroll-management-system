package com.payroll.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import org.junit.jupiter.api.Test;

class ModelTest {
    @Test
    void exposesEmployeeFieldsAndCanArchive() {
        Employee employee = new Employee("Ada", "ada@example.com", "Engineer", BigDecimal.TEN);

        assertThat(employee.getId()).isNull();
        assertThat(employee.getName()).isEqualTo("Ada");
        assertThat(employee.getEmail()).isEqualTo("ada@example.com");
        assertThat(employee.getPosition()).isEqualTo("Engineer");
        assertThat(employee.getMonthlySalary()).isEqualByComparingTo(BigDecimal.TEN);
        assertThat(employee.isActive()).isTrue();
        employee.archive();
        assertThat(employee.isActive()).isFalse();
    }

    @Test
    void exposesAttendanceFieldsAndUpdatesStatus() {
        LocalDate date = LocalDate.of(2026, 1, 2);
        Attendance attendance = new Attendance(3L, date, Attendance.Status.ABSENT);

        assertThat(attendance.getId()).isNull();
        assertThat(attendance.getEmployeeId()).isEqualTo(3L);
        assertThat(attendance.getWorkDate()).isEqualTo(date);
        attendance.setStatus(Attendance.Status.LEAVE);
        assertThat(attendance.getStatus()).isEqualTo(Attendance.Status.LEAVE);
    }

    @Test
    void exposesPayrollAndUserFields() {
        PayrollRecord payroll = new PayrollRecord(3L, YearMonth.of(2026, 1), BigDecimal.TEN);
        assertThat(payroll.getId()).isNull();
        assertThat(payroll.getEmployeeId()).isEqualTo(3L);
        assertThat(payroll.getPayMonth()).isEqualTo("2026-01");
        payroll.updateAmount(BigDecimal.ONE);
        assertThat(payroll.getAmount()).isEqualByComparingTo(BigDecimal.ONE);

        AppUser user = new AppUser("admin", "encoded", "ADMIN");
        assertThat(user.getUsername()).isEqualTo("admin");
        assertThat(user.getPasswordHash()).isEqualTo("encoded");
        assertThat(user.getRole()).isEqualTo("ADMIN");
    }
}
