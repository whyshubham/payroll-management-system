package com.payroll.repository;

import com.payroll.model.Employee;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    List<Employee> findAllByOrderByNameAsc();
    List<Employee> findByActiveTrueOrderByNameAsc();
    boolean existsByEmail(String email);
}
