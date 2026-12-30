package com.payroll.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.payroll.model.Attendance;
import com.payroll.model.Employee;
import com.payroll.repository.AttendanceRepository;
import com.payroll.repository.EmployeeRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class AttendanceControllerTest {
    @Mock
    AttendanceRepository attendance;
    @Mock
    EmployeeRepository employees;
    @InjectMocks
    AttendanceController controller;

    @Test
    void listsAttendanceForValidDateRange() {
        LocalDate from = LocalDate.of(2026, 1, 1);
        LocalDate to = from.plusDays(2);
        List<Attendance> records = List.of(new Attendance(7L, from, Attendance.Status.PRESENT));
        when(attendance.findByWorkDateBetweenOrderByWorkDateAscEmployeeIdAsc(from, to)).thenReturn(records);

        assertThat(controller.list(from, to)).isSameAs(records);
    }

    @Test
    void rejectsReversedDateRange() {
        assertThatThrownBy(() -> controller.list(LocalDate.of(2026, 1, 2), LocalDate.of(2026, 1, 1)))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        exception -> assertThat(exception.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST));
    }

    @Test
    void createsAttendanceWhenNoRecordExists() {
        Employee employee = new Employee("Ada", "ada@example.com", "Engineer", BigDecimal.TEN);
        LocalDate date = LocalDate.of(2026, 1, 2);
        when(employees.findById(7L)).thenReturn(Optional.of(employee));
        when(attendance.findByEmployeeIdAndWorkDate(7L, date)).thenReturn(Optional.empty());
        when(attendance.save(org.mockito.ArgumentMatchers.any(Attendance.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Attendance result = controller.record(new AttendanceController.AttendanceRequest(
                7L, date, Attendance.Status.PRESENT));

        assertThat(result.getEmployeeId()).isEqualTo(7L);
        assertThat(result.getWorkDate()).isEqualTo(date);
        assertThat(result.getStatus()).isEqualTo(Attendance.Status.PRESENT);
    }

    @Test
    void updatesExistingAttendance() {
        Employee employee = new Employee("Ada", "ada@example.com", "Engineer", BigDecimal.TEN);
        Attendance existing = new Attendance(7L, LocalDate.of(2026, 1, 2), Attendance.Status.ABSENT);
        when(employees.findById(7L)).thenReturn(Optional.of(employee));
        when(attendance.findByEmployeeIdAndWorkDate(7L, existing.getWorkDate())).thenReturn(Optional.of(existing));

        assertThat(controller.record(new AttendanceController.AttendanceRequest(
                7L, existing.getWorkDate(), Attendance.Status.PRESENT))).isSameAs(existing);
        assertThat(existing.getStatus()).isEqualTo(Attendance.Status.PRESENT);
        verify(attendance, org.mockito.Mockito.never()).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void rejectsMissingOrArchivedEmployee() {
        when(employees.findById(7L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> controller.record(new AttendanceController.AttendanceRequest(
                7L, LocalDate.now(), Attendance.Status.PRESENT)))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        exception -> assertThat(exception.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND));

        Employee archived = new Employee("Ada", "ada@example.com", "Engineer", BigDecimal.TEN);
        archived.archive();
        when(employees.findById(8L)).thenReturn(Optional.of(archived));
        assertThatThrownBy(() -> controller.record(new AttendanceController.AttendanceRequest(
                8L, LocalDate.now(), Attendance.Status.PRESENT)))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        exception -> assertThat(exception.getStatusCode()).isEqualTo(HttpStatus.CONFLICT));
    }
}
