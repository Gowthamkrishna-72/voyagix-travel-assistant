package com.travelassistant.controller;

import com.travelassistant.dto.Dtos.*;
import com.travelassistant.security.EncryptionUtil;
import com.travelassistant.security.LoginRateLimiter;
import com.travelassistant.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
	private final UserService users;
	private final AuthenticationManager authManager;
	private final EncryptionUtil crypto;
	private final LoginRateLimiter rateLimiter;

	public AuthController(UserService users, AuthenticationManager authManager, EncryptionUtil crypto,
			LoginRateLimiter rateLimiter) {
		this.users = users;
		this.authManager = authManager;
		this.crypto = crypto;
		this.rateLimiter = rateLimiter;
	}

	@PostMapping("/register")
	public ResponseEntity<?> register(@Valid @RequestBody RegisterReq req, HttpServletRequest httpReq) {
		String clientKey = "reg:" + clientIp(httpReq);
		if (rateLimiter.isBlocked(clientKey)) {
			return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
					.body(Map.of("error", "Too many registration attempts. Please try again later."));
		}
		rateLimiter.recordAttempt(clientKey);

		AuthRes res = users.register(req);
		Authentication auth = authManager.authenticate(
				new UsernamePasswordAuthenticationToken(req.getUsername().trim(), req.getPassword()));
		SecurityContextHolder.getContext().setAuthentication(auth);
		HttpSession session = httpReq.getSession(true);
		session.setAttribute("SPRING_SECURITY_CONTEXT", SecurityContextHolder.getContext());
		return ResponseEntity.status(HttpStatus.CREATED).body(res);
	}

	@PostMapping("/login")
	public ResponseEntity<?> login(@Valid @RequestBody LoginReq req, HttpServletRequest httpReq) {
		String username = req.getUsername().trim();
		String clientKey = "login:" + clientIp(httpReq) + ":" + username.toLowerCase();
		if (rateLimiter.isBlocked(clientKey)) {
			return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
					.body(Map.of("error", "Too many failed login attempts. Please try again in 5 minutes."));
		}

		try {
			Authentication auth = authManager
					.authenticate(new UsernamePasswordAuthenticationToken(username, req.getPassword()));
			rateLimiter.reset(clientKey);
			SecurityContextHolder.getContext().setAuthentication(auth);
			HttpSession session = httpReq.getSession(true);
			session.setAttribute("SPRING_SECURITY_CONTEXT", SecurityContextHolder.getContext());
			var u = users.require(username);
			return ResponseEntity.ok(new AuthRes(u.getUsername(), u.getRole().name(), u.getUserId()));
		} catch (Exception e) {
			rateLimiter.recordAttempt(clientKey);
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
					.body(Map.of("error", "Invalid username or password"));
		}
	}

	@GetMapping("/me")
	public ResponseEntity<?> me(Authentication auth) {
		if (auth == null || !auth.isAuthenticated()) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Not logged in"));
		}
		var u = users.require(auth.getName());
		var res = new AuthRes(u.getUsername(), u.getRole().name(), u.getUserId());
		res.setFullName(u.getFullName());
		res.setEmail(u.getEmail());
		res.setPhone(crypto.decrypt(u.getPhoneEncrypted()));
		res.setAddress(crypto.decrypt(u.getAddressEncrypted()));
		return ResponseEntity.ok(res);
	}

	@PutMapping("/me")
	public ResponseEntity<?> updateProfile(Authentication auth, @Valid @RequestBody UpdateProfileReq req) {
		if (auth == null || !auth.isAuthenticated()) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Not logged in"));
		}
		var u = users.require(auth.getName());
		var updated = users.updateProfile(u.getUserId(), req);
		return ResponseEntity.ok(new AuthRes(updated.getUsername(), updated.getRole().name(), updated.getUserId()));
	}

	private String clientIp(HttpServletRequest req) {
		String xff = req.getHeader("X-Forwarded-For");
		if (xff != null && !xff.isBlank()) {
			return xff.split(",")[0].trim();
		}
		return req.getRemoteAddr() != null ? req.getRemoteAddr() : "unknown";
	}
}
