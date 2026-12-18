package com.travelassistant.dao;

import com.travelassistant.model.Activity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class ActivityDao {
	private final JdbcTemplate jdbc;

	public ActivityDao(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	public List<Activity> findByDestinationId(Long destId) {
		return jdbc.query("select * from activities where destination_id=?", JdbcRowMappers.ACTIVITY, destId);
	}

	public Optional<Activity> findById(Long id) {
		List<Activity> list = jdbc.query("select * from activities where activity_id=?", JdbcRowMappers.ACTIVITY, id);
		return list.stream().findFirst();
	}

	public Long insert(Activity a) {
		String sql = "insert into activities(destination_id, name, category, price, duration_hours) values(?,?,?,?,?)";
		org.springframework.jdbc.support.KeyHolder kh = new org.springframework.jdbc.support.GeneratedKeyHolder();
		jdbc.update((java.sql.Connection con) -> {
			java.sql.PreparedStatement ps = con.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS);
			ps.setLong(1, a.getDestinationId());
			ps.setString(2, a.getName());
			ps.setString(3, a.getCategory() != null ? a.getCategory() : "Sightseeing");
			ps.setBigDecimal(4, a.getPrice());
			ps.setInt(5, a.getDurationHours() != null ? a.getDurationHours() : 2);
			return ps;
		}, kh);
		Number key = kh.getKey();
		return key == null ? null : key.longValue();
	}

	public boolean delete(Long activityId) {
		return jdbc.update("delete from activities where activity_id=?", activityId) > 0;
	}

	public long count() {
		Long c = jdbc.queryForObject("select count(*) from activities", Long.class);
		return c == null ? 0 : c;
	}

	public List<Map<String, Object>> findAllWithDestination(int limit) {
		String sql = """
				    select a.activity_id, a.destination_id, a.name, a.category, a.price, a.duration_hours, d.name as destination_name
				    from activities a
				    inner join destinations d on a.destination_id = d.destination_id
				    order by a.activity_id desc
				    limit ?
				""";
		return jdbc.queryForList(sql, limit);
	}

	public List<Map<String, Object>> searchActivities(String destinationName, String category, BigDecimal maxPrice) {
		StringBuilder sql = new StringBuilder("""
				select a.activity_id, a.destination_id, a.name, a.category, a.price, a.duration_hours, d.name as destination_name
				from activities a
				inner join destinations d on a.destination_id = d.destination_id
				where 1=1
				""");
		List<Object> params = new ArrayList<>();
		if (destinationName != null && !destinationName.isBlank()) {
			sql.append(" and lower(d.name) like lower(?)");
			params.add("%" + destinationName.trim() + "%");
		}
		if (category != null && !category.isBlank()) {
			sql.append(" and lower(a.category) like lower(?)");
			params.add("%" + category.trim() + "%");
		}
		if (maxPrice != null) {
			sql.append(" and a.price <= ?");
			params.add(maxPrice);
		}
		sql.append(" order by a.price asc limit 50");
		return jdbc.queryForList(sql.toString(), params.toArray());
	}
}
