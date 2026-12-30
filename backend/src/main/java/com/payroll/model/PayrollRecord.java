package com.payroll.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import java.time.YearMonth;

@Entity
@Table(name = "payslips", uniqueConstraints = @UniqueConstraint(columnNames = {"employee_id", "pay_month"}))
public class PayrollRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "employee_id", nullable = false)
    private Long employeeId;

    @Column(name = "pay_month", nullable = false, length = 7)
    private String payMonth;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    protected PayrollRecord() {
    }

    public PayrollRecord(Long employeeId, YearMonth payMonth, BigDecimal amount) {
        this.employeeId = employeeId;
        this.payMonth = payMonth.toString();
        this.amount = amount;
    }

    public Long getId() {
        return id;
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public String getPayMonth() {
        return payMonth;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void updateAmount(BigDecimal amount) {
        this.amount = amount;
    }
}
