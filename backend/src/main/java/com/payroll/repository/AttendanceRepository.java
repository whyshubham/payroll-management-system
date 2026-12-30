package com.payroll.repository;

import com.payroll.model.Attendance;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    Optional<Attendance> findByEmployeeIdAndWorkDate(Long employeeId, LocalDate workDate);
    List<Attendance> findByWorkDateBetweenOrderByWorkDateAscEmployeeIdAsc(LocalDate start, LocalDate end);
    List<Attendance> findByEmployeeIdAndWorkDateBetween(Long employeeId, LocalDate start, LocalDate end);
    void deleteAllByEmployeeId(Long employeeId);
}
