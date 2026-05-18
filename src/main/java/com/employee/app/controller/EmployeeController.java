package com.employee.app.controller;

import com.employee.app.service.EmployeeService;

import com.employee.app.entity.Employee;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/employees")
@CrossOrigin
public class EmployeeController {

	private final EmployeeService service;

	public EmployeeController(EmployeeService service) {
		this.service = service;
	}

	// GET ALL
	@GetMapping
	public ResponseEntity<List<Employee>> getAllEmployees() {
		return ResponseEntity.ok(service.getAllEmployees());
	}

	// CREATE
	@PostMapping
	public ResponseEntity<Employee> addEmployee(@RequestBody Employee employee) {
		return ResponseEntity.ok(service.saveEmployee(employee));
	}

	// GET BY ID
	@GetMapping("/{id}")
	public ResponseEntity<Employee> getEmployee(@PathVariable Integer id) {

		Employee emp = service.getEmployeeById(id);

		if (emp == null) {
			return ResponseEntity.notFound().build();
		}

		return ResponseEntity.ok(emp);
	}

	// UPDATE
	@PutMapping("/{id}")
	public ResponseEntity<Employee> updateEmployee(@PathVariable Integer id, @RequestBody Employee employee) {

		employee.setId(id);
		return ResponseEntity.ok(service.saveEmployee(employee));
	}

	// DELETE
	@DeleteMapping("/{id}")
	public ResponseEntity<?> deleteEmployee(@PathVariable Integer id) {
		service.deleteEmployee(id);
		return ResponseEntity.ok().build();
	}

	@PostMapping("/import")
	public ResponseEntity<?> importCSV(@RequestParam("file") MultipartFile file) {

		List<String> errors = service.importCsv(file);

		if (errors.isEmpty()) {
			return ResponseEntity.ok("CSV imported successfully");
		} else {
			return ResponseEntity.badRequest().body(errors);
		}
	}

}
