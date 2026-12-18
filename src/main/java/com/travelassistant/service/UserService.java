package com.travelassistant.service;

import com.travelassistant.dao.UserDao;
import com.travelassistant.dto.Dtos.*;
import com.travelassistant.exception.ResourceNotFoundException;
import com.travelassistant.exception.UsernameAlreadyExistsException;
import com.travelassistant.model.User;
import com.travelassistant.security.EncryptionUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
public class UserService {
	private final UserDao users;
	private final PasswordEncoder encoder;
	private final EncryptionUtil crypto;

	public UserService(UserDao users, PasswordEncoder encoder, EncryptionUtil crypto) {
		this.users = users;
		this.encoder = encoder;
		this.crypto = crypto;
	}

	@Transactional
	public AuthRes register(RegisterReq r) {
		String username = r.getUsername().trim();
		if (users.findByUsername(username).isPresent()) {
			throw new UsernameAlreadyExistsException("Username is already taken");
		}
		User u = new User();
		u.setUsername(username);
		u.setPasswordHash(encoder.encode(r.getPassword()));// BCrypt
		u.setFullName(r.getFullName() != null ? r.getFullName().trim() : null);
		u.setEmail(r.getEmail() != null ? r.getEmail().trim() : null);
		u.setPhoneEncrypted(crypto.encrypt(r.getPhone()));// AES-GCM
		u.setAddressEncrypted(crypto.encrypt(r.getAddress()));// AES-GCM
		u.setRole(User.Role.CUSTOMER);
		u.setClearance(User.Clearance.CONFIDENTIAL);
		u.setEnabled(true);
		Long id = users.insert(u);
		u.setUserId(id);
		return new AuthRes(u.getUsername(), u.getRole().name(), u.getUserId());
	}

	public User require(String username) {
		return users.findByUsername(username)
				.orElseThrow(() -> new ResourceNotFoundException("User not found"));
	}

	@org.springframework.transaction.annotation.Transactional
	public User updateProfile(Long userId, UpdateProfileReq r) {
		User u = users.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("User not found"));
		if (r.getFullName() != null)
			u.setFullName(r.getFullName());
		if (r.getEmail() != null)
			u.setEmail(r.getEmail());
		if (r.getPhone() != null)
			u.setPhoneEncrypted(crypto.encrypt(r.getPhone()));
		if (r.getAddress() != null)
			u.setAddressEncrypted(crypto.encrypt(r.getAddress()));
		users.updateProfile(userId, u.getFullName(), u.getEmail(), u.getPhoneEncrypted(), u.getAddressEncrypted());
		return u;
	}

}
