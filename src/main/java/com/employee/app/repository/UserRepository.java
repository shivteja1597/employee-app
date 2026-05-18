package com.employee.app.repository;

import com.employee.app.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Integer> {

	User findByUsername(String username);// Used for authentication

	void deleteByUsername(String username);// Used for deleting employee
}
