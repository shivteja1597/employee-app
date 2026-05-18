package com.employee.app.config;

import com.employee.app.repository.UserRepository;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Bean;

import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.Customizer;

import org.springframework.security.core.userdetails.UserDetailsService;//Authentication api used to specify which database to use
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.core.userdetails.User;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.web.SecurityFilterChain;

import org.springframework.web.cors.*;

import java.util.List;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

	// Dependency Injection
	private final UserRepository userRepository;

	public SecurityConfig(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	// Load users from DB
	@Bean
	public UserDetailsService userDetailsService() {
		return username -> {
			var user = userRepository.findByUsername(username);

			if (user == null) {
				throw new UsernameNotFoundException("User not found");
			}
			// converts DB user into Spring Security format like username = db username ,
			// password = Db password
			return User.withUsername(user.getUsername()).password(user.getPassword()).roles(user.getRole()).build();
		};
	}

	// Security rules
	@Bean

	// Spring passes an empty security object to configure it step by step
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

		// csrf is disabled because I am using Basic Auth Header not session based login
		// like cookies
		http.cors(Customizer.withDefaults()).csrf(csrf -> csrf.disable())
				.authorizeHttpRequests(auth -> auth.requestMatchers("/api/employees/**")
						.hasAnyRole("ADMIN", "MANAGER", "EMPLOYEE").anyRequest().authenticated())
				.httpBasic(basic -> basic.authenticationEntryPoint((req, res, ex) -> {
					res.setStatus(401);
					res.getWriter().write("Unauthorized");
				}));

		return http.build();// Creates SecurityFilterChain
	}

	// Global CORS for React
	@Bean
	public CorsConfigurationSource corsConfigurationSource() {

		CorsConfiguration config = new CorsConfiguration();
		config.setAllowedOrigins(List.of("http://localhost:3000"));
		config.setAllowedMethods(List.of("*"));
		config.setAllowedHeaders(List.of("*"));
		config.setAllowCredentials(true);// allows sending basic auth header

		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		source.registerCorsConfiguration("/**", config);

		return source;
	}

	// Password encoder
	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
}
