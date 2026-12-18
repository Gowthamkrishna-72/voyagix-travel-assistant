package com.travelassistant.config;

import com.travelassistant.dao.UserDao;
import com.travelassistant.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataSeeder {
	private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

	@Value("${app.seed-demo-users:false}")
	private boolean seedDemoUsers;

	@Bean
	CommandLineRunner seedUsers(UserDao users, PasswordEncoder encoder) {
		return args -> {
			if (!seedDemoUsers) {
				return;
			}
			if (users.count() > 0) {
				return;
			}
			log.warn("Seeding demo users (admin, agent, alice) because app.seed-demo-users=true. Disable this in production!");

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
