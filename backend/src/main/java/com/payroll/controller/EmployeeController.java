package com.payroll.controller;

import com.payroll.model.Employee;
import com.payroll.service.EmployeeService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {
    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping
    public List<Employee> list(@RequestParam(defaultValue = "false") boolean includeArchived) {
        return employeeService.list(includeArchived);
    }

    @PostMapping
    public Employee create(@Valid @RequestBody EmployeeRequest request) {
        return employeeService.create(request.name(), request.email(), request.position(), request.monthlySalary());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remove(@PathVariable long id, @RequestParam(defaultValue = "false") boolean hard) {
        employeeService.remove(id, hard);
        return ResponseEntity.noContent().build();
    }

    public record EmployeeRequest(@NotBlank String name, @Email @NotBlank String email,
                                  @NotBlank String position,
                                  @NotNull @DecimalMin(value = "0.01") BigDecimal monthlySalary) {
    }
}
