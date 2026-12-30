package com.payroll.repository;

import com.payroll.model.PayrollRecord;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PayrollRecordRepository extends JpaRepository<PayrollRecord, Long> {
    boolean existsByEmployeeId(Long employeeId);
    Optional<PayrollRecord> findByEmployeeIdAndPayMonth(Long employeeId, String payMonth);
    List<PayrollRecord> findByPayMonthOrderByEmployeeIdAsc(String payMonth);
}
