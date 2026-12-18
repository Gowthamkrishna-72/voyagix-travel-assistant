package com.travelassistant.security;

import com.travelassistant.dao.UserDao;
import com.travelassistant.model.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import java.util.List;


@Service
public class CustomUserDetailsService implements UserDetailsService {
	private final UserDao users;

	public CustomUserDetailsService(UserDao users) {
		this.users = users;
	}

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		User u = users.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException("No user " + username));
		List<GrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_" + u.getRole().name()));
		return org.springframework.security.core.userdetails.User.withUsername(u.getUsername())
				.password(u.getPasswordHash()).authorities(authorities).disabled(!u.isEnabled()).build();
	}
}
