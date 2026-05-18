package com.employee.app.service;

import java.util.ArrayList;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.employee.app.entity.Employee;
import com.employee.app.entity.User;
import com.employee.app.repository.EmployeeRepository;
import com.employee.app.repository.UserRepository;

import com.opencsv.CSVReader;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStreamReader;
import java.time.LocalDate;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmployeeService {

	private final EmployeeRepository repository;
	private final UserRepository userRepository;
	private final PasswordEncoder encoder;

	public EmployeeService(EmployeeRepository repository, UserRepository userRepository, PasswordEncoder encoder) {
		this.repository = repository;
		this.userRepository = userRepository;
		this.encoder = encoder;
	}

	// GET ALL
	public List<Employee> getAllEmployees() {
		return repository.findAll();
	}

	// GET BY ID
	public Employee getEmployeeById(Integer id) {
		return repository.findById(id).orElse(null);
	}

	// SAVE / UPDATE
	public Employee saveEmployee(Employee employee) {

		// NEW EMPLOYEE
		if (employee.getId() == null) {

			employee.setEmployeeID(null);

			Employee saved = repository.save(employee);

			String code = "EMP" + String.format("%03d", saved.getId());
			saved.setEmployeeID(code);
			saved = repository.save(saved);

			// create login user if not exists
			User existingUser = userRepository.findByUsername(code);

			if (existingUser == null) {
				User user = new User();
				user.setUsername(code);
				user.setPassword(encoder.encode("voziq"));
				user.setRole(saved.getRole());

				userRepository.save(user);
			}

			return saved;
		}

		// UPDATE EMPLOYEE
		Employee updated = repository.save(employee);

		// update user role if changed
		User user = userRepository.findByUsername(updated.getEmployeeID());

		if (user != null) {
			user.setRole(updated.getRole());
			userRepository.save(user);
		}

		return updated;
	}

	// DELETE EMPLOYEE + LOGIN
	public void deleteEmployee(Integer id) {

		Employee emp = repository.findById(id).orElse(null);

		if (emp != null) {

			repository.deleteById(id);

			User user = userRepository.findByUsername(emp.getEmployeeID());

			if (user != null) {
				userRepository.delete(user);
			}
		}
	}

	@Transactional
	public List<String> importCsv(MultipartFile file) {

		List<String> errors = new ArrayList<>();
		List<Employee> validEmployees = new ArrayList<>();

		try (CSVReader reader = new CSVReader(new InputStreamReader(file.getInputStream()))) {

			List<String[]> rows = reader.readAll();

			if (rows.isEmpty()) {
				errors.add("CSV file is empty");
				return errors;
			}

			String[] header = rows.get(0);
			Map<String, Integer> columnMap = new HashMap<>();

			for (int i = 0; i < header.length; i++) {
				columnMap.put(header[i].trim().toLowerCase(), i);
			}

			String[] requiredColumns = { "name", "email", "department", "age", "salary", "active", "joiningdate",
					"role" };

			for (String col : requiredColumns) {
				if (!columnMap.containsKey(col)) {
					errors.add("Missing required column: " + col);
					return errors;
				}
			}

			for (int i = 1; i < rows.size(); i++) {

				String[] row = rows.get(i);
				int rowNumber = i + 1;

				try {

					String name = row[columnMap.get("name")].trim();
					String email = row[columnMap.get("email")].trim();
					String department = row[columnMap.get("department")].trim();

					int age = Integer.parseInt(row[columnMap.get("age")].trim());
					float salary = Float.parseFloat(row[columnMap.get("salary")].trim());

					String activeValue = row[columnMap.get("active")].trim().toLowerCase();
					if (!activeValue.equals("true") && !activeValue.equals("false"))
						throw new Exception("Active must be true or false");

					boolean active = Boolean.parseBoolean(activeValue);

					LocalDate joiningDate = LocalDate.parse(row[columnMap.get("joiningdate")].trim());

					String role = row[columnMap.get("role")].trim().toUpperCase();

					// CSV Validations
					if (name.isEmpty())
						throw new Exception("Name required");

					if (!email.matches("^[A-Za-z0-9._%+-]+@gmail\\.com$"))
						throw new Exception("Invalid Gmail");

					if (repository.existsByEmailIgnoreCase(email))
						throw new Exception("Duplicate email");

					if (!department.matches("^[A-Za-z ]+$"))
						throw new Exception("Department must contain letters only");

					if (age < 18 || age > 65)
						throw new Exception("Age must be 18-65");

					if (salary < 10000)
						throw new Exception("Minimum salary is 10000");

					if (joiningDate.isBefore(LocalDate.of(2012, 1, 1)))
						throw new Exception("Joining date must be 2012 or later");

					if (joiningDate.isAfter(LocalDate.now()))
						throw new Exception("Future joining date not allowed");

					if (!role.equals("EMPLOYEE") && !role.equals("MANAGER"))
						throw new Exception("Invalid role (ADMIN not allowed)");

					// if valid record add to list
					Employee emp = new Employee();
					emp.setName(name);
					emp.setEmail(email);
					emp.setDepartment(department);
					emp.setAge(age);
					emp.setSalary(salary);
					emp.setActive(active);
					emp.setJoiningDate(joiningDate);
					emp.setRole(role);

					validEmployees.add(emp);

				} catch (Exception ex) {
					errors.add("Row " + rowNumber + ": " + ex.getMessage());
				}
			}

			// If errors then throw error and do not save
			if (!errors.isEmpty()) {
				return errors;
			}

			// if no errors then save
			for (Employee emp : validEmployees) {
				saveEmployee(emp);
			}

		} catch (Exception e) {
			errors.add("File processing failed: " + e.getMessage());
		}

		return errors;
	}

}
