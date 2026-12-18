package com.travelassistant.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import com.travelassistant.security.CustomUserDetailsService;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {
	private final CustomUserDetailsService userDetails;

	public SecurityConfig(CustomUserDetailsService userDetails) {
		this.userDetails = userDetails;
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	public DaoAuthenticationProvider authProvider() {
		DaoAuthenticationProvider p = new DaoAuthenticationProvider();
		p.setUserDetailsService(userDetails);
		p.setPasswordEncoder(passwordEncoder());
		return p;
	}

	@Bean
	public AuthenticationManager authenticationManager(AuthenticationConfiguration cfg) throws Exception {
		return cfg.getAuthenticationManager();
	}

	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		http.csrf(csrf -> csrf.disable())
						.sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
						.sessionFixation(fix -> fix.migrateSession()))
						
						.authorizeHttpRequests(a -> a
						// Public assets and APIs
						.requestMatchers("/", "/index.html", "/favicon.ico", "/css/**", "/js/**", "/images/**",
								"/assets/**", "/*.html")
						.permitAll().requestMatchers("/api/auth/**", "/api/public/**").permitAll()

						// Role-Based Endpoint Restrictions
						.requestMatchers("/api/admin/**").hasRole("ADMIN").requestMatchers("/api/agent/**")
						.hasAnyRole("TRAVEL_AGENT", "ADMIN")

						// Any other API requires a session
						.anyRequest().authenticated())
						
						.logout(l -> l.logoutUrl("/api/auth/logout").invalidateHttpSession(true).deleteCookies("JSESSIONID")
						.logoutSuccessHandler((req, res, auth) -> res.setStatus(200)));
		return http.build();
	}
}