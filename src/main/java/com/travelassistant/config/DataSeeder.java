package com.travelassistant.config;

import com.travelassistant.dao.UserDao;
import com.travelassistant.model.User;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;


@Configuration
public class DataSeeder {
	@Bean
	CommandLineRunner seedUsers(UserDao users, PasswordEncoder encoder) {
		return args -> {
			if (users.count() > 0) {
				return;
			}
			User admin = new User();
			admin.setUsername("admin");
			admin.setPasswordHash(encoder.encode("admin123"));
			admin.setFullName("Admin");
			admin.setEmail("admin@travel.ai");
			admin.setRole(User.Role.ADMIN);
			admin.setClearance(User.Clearance.TOP_SECRET);
			admin.setEnabled(true);
			users.insert(admin);
			User agent = new User();
			agent.setUsername("agent");
			agent.setPasswordHash(encoder.encode("agent123"));
			agent.setFullName("Agent");
			agent.setEmail("agent@travel.ai");
			agent.setRole(User.Role.TRAVEL_AGENT);
			agent.setClearance(User.Clearance.SECRET);
			agent.setEnabled(true);
			users.insert(agent);
			User alice = new User();
			alice.setUsername("alice");
			alice.setPasswordHash(encoder.encode("alice123"));
			alice.setFullName("Alice");
			alice.setEmail("alice@travel.ai");
			alice.setRole(User.Role.CUSTOMER);
			alice.setClearance(User.Clearance.CONFIDENTIAL);
			alice.setEnabled(true);
			users.insert(alice);
		};
	}
}