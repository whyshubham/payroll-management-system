package com.payroll.controller;

import com.payroll.model.PayrollRecord;
import com.payroll.service.PayrollService;
import java.time.YearMonth;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payroll")
public class PayrollController {
    private final PayrollService payrollService;

    public PayrollController(PayrollService payrollService) {
        this.payrollService = payrollService;
    }

    @PostMapping("/{month}/run")
    public List<PayrollRecord> run(@PathVariable YearMonth month) {
        return payrollService.run(month);
    }

    @GetMapping("/{month}")
    public List<PayrollRecord> get(@PathVariable YearMonth month) {
        return payrollService.get(month);
    }
}
