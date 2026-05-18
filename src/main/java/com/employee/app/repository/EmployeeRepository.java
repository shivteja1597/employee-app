package com.employee.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.employee.app.entity.Employee;

public interface EmployeeRepository extends JpaRepository<Employee, Integer> {
	boolean existsByEmailIgnoreCase(String email);

}