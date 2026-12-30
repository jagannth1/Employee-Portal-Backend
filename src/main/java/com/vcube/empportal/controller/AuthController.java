package com.vcube.empportal.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vcube.empportal.dto.LoginRequest;
import com.vcube.empportal.dto.LoginResponse;
import com.vcube.empportal.security.JwtUtil;

import jakarta.annotation.PostConstruct;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

	@Value("${app.admin.username}")
	private String adminUsername;

	@Value("${app.admin.password}")
	private String rawAdminPassword;

	private String encodedAdminPassword;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private JwtUtil jwtUtil;

	@PostConstruct
	public void init() {
		// BCrypt encryption applied on configured admin password at startup
		this.encodedAdminPassword = passwordEncoder.encode(rawAdminPassword);
	}

	@PostMapping("/login")
	public ResponseEntity<?> login(@RequestBody LoginRequest request) {
		if (request.getUsername() == null || request.getPassword() == null) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body(Map.of("message", "Username and password are required"));
		}

		boolean usernameMatches = adminUsername.equals(request.getUsername().trim());
		boolean passwordMatches = passwordEncoder.matches(request.getPassword(), encodedAdminPassword);

		if (usernameMatches && passwordMatches) {
			String token = jwtUtil.generateToken(adminUsername, "ADMIN");
			return ResponseEntity.ok(new LoginResponse(token, adminUsername, "ADMIN"));
		}

		return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
				.body(Map.of("message", "Invalid Admin Username or Password"));
	}
}