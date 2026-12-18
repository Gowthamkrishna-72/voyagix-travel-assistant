package com.travelassistant.controller;

import com.travelassistant.dto.Dtos.*;
import com.travelassistant.security.EncryptionUtil;
import com.travelassistant.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
	private final UserService users;
	private final AuthenticationManager authManager;
	private final EncryptionUtil crypto;

	public AuthController(UserService users, AuthenticationManager authManager, EncryptionUtil crypto) {
		this.users = users;
		this.authManager = authManager;
		this.crypto = crypto;
	}

	@PostMapping("/register")
	public AuthRes register(@Valid @RequestBody RegisterReq req, HttpServletRequest httpReq) {
		AuthRes res = users.register(req);
		Authentication auth = authManager
				.authenticate(new UsernamePasswordAuthenticationToken(req.getUsername(), req.getPassword()));
		SecurityContextHolder.getContext().setAuthentication(auth);
		HttpSession session = httpReq.getSession(true);
		session.setAttribute("SPRING_SECURITY_CONTEXT", SecurityContextHolder.getContext());
		return res;
	}

	@PostMapping("/login")
	public ResponseEntity<?> login(@Valid @RequestBody LoginReq req, HttpServletRequest httpReq) {
		try {
			Authentication auth = authManager
					.authenticate(new UsernamePasswordAuthenticationToken(req.getUsername(), req.getPassword()));
			SecurityContextHolder.getContext().setAuthentication(auth);
			HttpSession session = httpReq.getSession(true);
			session.setAttribute("SPRING_SECURITY_CONTEXT", SecurityContextHolder.getContext());
			var u = users.require(req.getUsername());
			return ResponseEntity.ok(new AuthRes(u.getUsername(), u.getRole().name(), u.getUserId()));
		} catch (Exception e) {
			return ResponseEntity.status(401).body("Invalid credentials");
		}
	}

	@GetMapping("/me")
	public ResponseEntity<?> me(Authentication auth) {
		if (auth == null) {
			return ResponseEntity.status(401).body("Not logged in");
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
		if (auth == null) {
			return ResponseEntity.status(401).body("Not logged in");
		}
		var u = users.require(auth.getName());
		var updated = users.updateProfile(u.getUserId(), req);
		return ResponseEntity.ok(new AuthRes(updated.getUsername(), updated.getRole().name(), updated.getUserId()));
	}
}