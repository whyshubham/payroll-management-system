package com.payroll.service;

import com.payroll.model.Attendance;
import com.payroll.model.Employee;
import com.payroll.model.PayrollRecord;
import com.payroll.repository.AttendanceRepository;
import com.payroll.repository.EmployeeRepository;
import com.payroll.repository.PayrollRecordRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PayrollService {
    private final EmployeeRepository employees;
    private final AttendanceRepository attendance;
    private final PayrollRecordRepository payrollRecords;

    public PayrollService(EmployeeRepository employees, AttendanceRepository attendance,
                          PayrollRecordRepository payrollRecords) {
        this.employees = employees;
        this.attendance = attendance;
        this.payrollRecords = payrollRecords;
    }

    @Transactional
    public List<PayrollRecord> run(YearMonth month) {
        LocalDate start = month.atDay(1);
        LocalDate end = month.atEndOfMonth();
        long workdays = start.datesUntil(end.plusDays(1))
                .filter(date -> date.getDayOfWeek() != DayOfWeek.SATURDAY
                        && date.getDayOfWeek() != DayOfWeek.SUNDAY)
                .count();
        List<Employee> activeEmployees = employees.findByActiveTrueOrderByNameAsc();
        for (Employee employee : activeEmployees) {
            long paidDays = attendance.findByEmployeeIdAndWorkDateBetween(employee.getId(), start, end).stream()
                    .filter(record -> record.getWorkDate().getDayOfWeek() != DayOfWeek.SATURDAY
                            && record.getWorkDate().getDayOfWeek() != DayOfWeek.SUNDAY
                            && record.getStatus() != Attendance.Status.ABSENT)
                    .count();
            BigDecimal amount = workdays == 0 ? BigDecimal.ZERO : employee.getMonthlySalary()
                    .multiply(BigDecimal.valueOf(paidDays))
                    .divide(BigDecimal.valueOf(workdays), 2, RoundingMode.HALF_UP);
            PayrollRecord record = payrollRecords.findByEmployeeIdAndPayMonth(employee.getId(), month.toString())
                    .map(existing -> {
                        existing.updateAmount(amount);
                        return existing;
                    })
                    .orElseGet(() -> new PayrollRecord(employee.getId(), month, amount));
            payrollRecords.save(record);
        }
        return payrollRecords.findByPayMonthOrderByEmployeeIdAsc(month.toString());
    }

    public List<PayrollRecord> get(YearMonth month) {
        return payrollRecords.findByPayMonthOrderByEmployeeIdAsc(month.toString());
    }
}
