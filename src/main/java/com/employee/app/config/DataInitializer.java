package com.employee.app.config;

import com.employee.app.entity.User;

import com.employee.app.repository.UserRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

	@Bean
	CommandLineRunner initUsers(UserRepository repo, PasswordEncoder encoder) {
		return args -> {

			if (repo.count() == 0) {

				User admin = new User();
				admin.setUsername("admin");
				admin.setPassword(encoder.encode("voziq"));
				admin.setRole("ADMIN");

				repo.save(admin);

				System.out.println("Default admin created: admin / voziq");
			}
		};
	}
}
