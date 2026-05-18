package com.employee.app.controller;

import org.springframework.security.core.Authentication;

import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

	@GetMapping("/me")
	public Map<String, String> me(Authentication auth) {
		return Map.of("role", auth.getAuthorities().iterator().next().getAuthority().replace("ROLE_", ""));
	}
}
