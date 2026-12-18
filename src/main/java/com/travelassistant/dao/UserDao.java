package com.travelassistant.dao;

import com.travelassistant.model.User;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;


@Repository
public class UserDao {
	private final JdbcTemplate jdbc;

	public UserDao(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	public Optional<User> findByUsername(String username) {
		List<User> list = jdbc.query("select * from users where username=?", JdbcRowMappers.USER, username);
		return list.stream().findFirst();
	}

	public Optional<User> findById(Long id) {
		List<User> list = jdbc.query("select * from users where user_id=?", JdbcRowMappers.USER, id);
		return list.stream().findFirst();
	}

	public List<User> findAll() {
		return jdbc.query("select * from users order by user_id", JdbcRowMappers.USER);
	}

	public long count() {
		Long c = jdbc.queryForObject("select count(*) from users", Long.class);
		return c == null ? 0 : c;
	}

	public Long insert(User u) {
		String sql = "insert into users(username, password_hash, full_name, email, phone_encrypted, address_encrypted, role, clearance, enabled) values(?,?,?,?,?,?,?,?,?)";
		KeyHolder kh = new GeneratedKeyHolder();
		jdbc.update((Connection con) -> {
			PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
			ps.setString(1, u.getUsername());
			ps.setString(2, u.getPasswordHash());
			ps.setString(3, u.getFullName());
			ps.setString(4, u.getEmail());
			ps.setString(5, u.getPhoneEncrypted());
			ps.setString(6, u.getAddressEncrypted());
			ps.setString(7, u.getRole().name());
			ps.setString(8, u.getClearance().name());
			ps.setBoolean(9, u.isEnabled());
			return ps;
		}, kh);
		Number key = kh.getKey();
		return key == null ? null : key.longValue();
	}

	public int updateProfile(Long userId, String fullName, String email, String phoneEnc, String addressEnc) {
		return jdbc.update("update users set full_name=?,email=?,phone_encrypted=?,address_encrypted=? where user_id=?",
				fullName, email, phoneEnc, addressEnc, userId);
	}
}