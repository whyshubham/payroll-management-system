package com.payroll.controller;

import com.payroll.model.Attendance;
import com.payroll.repository.AttendanceRepository;
import com.payroll.repository.EmployeeRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {
    private final AttendanceRepository attendance;
    private final EmployeeRepository employees;

    public AttendanceController(AttendanceRepository attendance, EmployeeRepository employees) {
        this.attendance = attendance;
        this.employees = employees;
    }

    @GetMapping
    public List<Attendance> list(@RequestParam LocalDate from, @RequestParam LocalDate to) {
        if (from.isAfter(to)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "'from' must be on or before 'to'");
        }
        return attendance.findByWorkDateBetweenOrderByWorkDateAscEmployeeIdAsc(from, to);
    }

    @PostMapping
    @Transactional
    public Attendance record(@Valid @RequestBody AttendanceRequest request) {
        var employee = employees.findById(request.employeeId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found"));
        if (!employee.isActive()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cannot record attendance for an archived employee");
        }
        return attendance.findByEmployeeIdAndWorkDate(request.employeeId(), request.workDate())
                .map(existing -> {
                    existing.setStatus(request.status());
                    return existing;
                })
                .orElseGet(() -> attendance.save(
                        new Attendance(request.employeeId(), request.workDate(), request.status())));
    }

    public record AttendanceRequest(@NotNull Long employeeId, @NotNull LocalDate workDate,
                                    @NotNull Attendance.Status status) {
    }
}
