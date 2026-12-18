package com.travelassistant.dao;

import com.travelassistant.model.Hotel;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.*;

@Repository
public class HotelDao {
	private final JdbcTemplate jdbc;

	public HotelDao(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	public Optional<Hotel> findById(Long id) {
		List<Hotel> list = jdbc.query("select * from hotels where hotel_id=?", JdbcRowMappers.HOTEL, id);
		return list.stream().findFirst();
	}

	/** Dynamically-built, fully parameterized search (safe from SQL injection). */
	public List<Hotel> search(Long destinationId, BigDecimal maxPrice, Integer minStars, Boolean pool, Boolean wifi,
			Boolean breakfast) {
		StringBuilder sql = new StringBuilder("select * from hotels where 1=1");
		List<Object> params = new ArrayList<>();

		if (destinationId != null) {
			sql.append(" and destination_id = ?");
			params.add(destinationId);
		}
		if (maxPrice != null) {
			sql.append(" and price_per_night <= ?");
			params.add(maxPrice);
		}
		if (minStars != null) {
			sql.append(" and star_rating >= ?");
			params.add(minStars);
		}
		if (Boolean.TRUE.equals(pool))
			sql.append(" and swimming_pool = TRUE");
		if (Boolean.TRUE.equals(wifi))
			sql.append(" and wifi = TRUE");
		if (Boolean.TRUE.equals(breakfast))
			sql.append(" and breakfast = TRUE");

		sql.append(" order by user_rating desc");
		return jdbc.query(sql.toString(), JdbcRowMappers.HOTEL, params.toArray());
	}

	/** NATIVE INNER JOIN — used by the AI pipeline. */
	public List<Map<String, Object>> findHotelsWithDestinationName(BigDecimal maxPrice, Boolean pool) {
		StringBuilder sql = new StringBuilder("""
				select h.hotel_id, h.name as hotel_name, h.price_per_night, h.star_rating, h.user_rating,
				       h.swimming_pool, h.wifi, h.breakfast, h.room_capacity,
				       d.name as destination_name, d.region
				from hotels h
				inner join destinations d on h.destination_id = d.destination_id
				where 1=1
				""");
		List<Object> params = new ArrayList<>();
		if (maxPrice != null) {
			sql.append(" and h.price_per_night <= ?");
			params.add(maxPrice);
		}
		if (Boolean.TRUE.equals(pool))
			sql.append(" and h.swimming_pool = TRUE");

		sql.append(" order by h.user_rating desc");
		return jdbc.query(sql.toString(), (rs, n) -> {
			Map<String, Object> m = new LinkedHashMap<>();
			m.put("hotelId", rs.getLong("hotel_id"));
			m.put("hotelName", rs.getString("hotel_name"));
			m.put("pricePerNight", rs.getBigDecimal("price_per_night"));
			m.put("starRating", rs.getInt("star_rating"));
			m.put("userRating", rs.getBigDecimal("user_rating"));
			m.put("swimmingPool", rs.getBoolean("swimming_pool"));
			m.put("wifi", rs.getBoolean("wifi"));
			m.put("breakfast", rs.getBoolean("breakfast"));
			m.put("roomCapacity", rs.getInt("room_capacity"));
			m.put("destinationName", rs.getString("destination_name"));
			m.put("region", rs.getString("region"));
			return m;
		}, params.toArray());
	}

	/** NATIVE SCALAR SUBQUERY — priced above global average. */
	public List<Hotel> findPremiumHotels() {
		return jdbc.query("""
				select * from hotels as h
				where h.price_per_night>(select avg(price_per_night) from hotels)
				order by h.price_per_night desc
				""", JdbcRowMappers.HOTEL);
	}

	/** NATIVE CORRELATED SUBQUERY — above average of own destination. */
	public List<Hotel> findAboveDestinationAverage() {
		return jdbc.query("""
				select h1.* from hotels as h1
				where h1.price_per_night>(
				    select avg(h2.price_per_night) from hotels as h2
				    where h2.destination_id=h1.destination_id
				)
				order by h1.destination_id, h1.price_per_night
				""", JdbcRowMappers.HOTEL);
	}

	/** NATIVE EXISTS SUBQUERY — destinations with a 5-star hotel. */
	public List<Map<String, Object>> findDestinationsWithFiveStar() {
		return jdbc.query("""
				select d.destination_id, d.name, d.region
				from destinations d
				where exists(
				    select 1 from hotels h
				    where h.destination_id=d.destination_id and h.star_rating=5
				)
				order by d.name
				""", (rs, n) -> {
			Map<String, Object> m = new LinkedHashMap<String, Object>();
			m.put("destinationId", rs.getLong("destination_id"));
			m.put("name", rs.getString("name"));
			m.put("region", rs.getString("region"));
			return m;
		});
	}

	/** NATIVE JOIN + GROUP BY + HAVING — per-destination stats. */
	public List<Map<String, Object>> destinationStats() {
		return jdbc.query("""
				select d.name as destination,
				       count(h.hotel_id) as hotel_count,
				       round(AVG(h.user_rating),2) as avg_rating,
				       min(h.price_per_night) as cheapest
				from destinations as d
				inner join hotels as h
				on d.destination_id=h.destination_id
				group by d.destination_id,d.name
				having count(h.hotel_id)>=1
				order by avg_rating desc
				""", (rs, n) -> {
			Map<String, Object> m = new LinkedHashMap<String, Object>();
			m.put("destination", rs.getString("destination"));
			m.put("hotelCount", rs.getLong("hotel_count"));
			m.put("avgRating", rs.getBigDecimal("avg_rating"));
			m.put("cheapest", rs.getBigDecimal("cheapest"));
			return m;
		});
	}

	/** NATIVE LEFT JOIN + aggregate — per-user spend. */
	public List<Map<String, Object>> userSpendReport() {
		return jdbc.query(
				"""
						select u.user_id,u.username,u.role,coalesce(SUM(b.total_amount),0) as total_spent,count(b.booking_id) as bookings
						from users as u
						left join bookings b on u.user_id=b.user_id and b.status <> 'CANCELLED'
						group by u.user_id, u.username, u.role
						order by total_spent desc
						""",
				(rs, n) -> {
					Map<String, Object> m = new LinkedHashMap<String, Object>();
					m.put("userId", rs.getLong("user_id"));
					m.put("username", rs.getString("username"));
					m.put("role", rs.getString("role"));
					m.put("totalSpent", rs.getBigDecimal("total_spent"));
					m.put("bookings", rs.getLong("bookings"));
					return m;
				});
	}

	public List<Hotel> findByNameContainingIgnoreCase(String name) {
		return jdbc.query("select * from hotels where lower(name) like lower(?)", JdbcRowMappers.HOTEL,
				"%" + name + "%");
	}

	public Long insert(Hotel h) {
		String sql = "INSERT INTO hotels (destination_id, name, price_per_night, star_rating, user_rating, swimming_pool, wifi, breakfast, room_capacity) "
				+ "VALUES (?,?,?,?,?,?,?,?,?)";
		KeyHolder kh = new GeneratedKeyHolder();
		jdbc.update((Connection con) -> {
			PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
			ps.setLong(1, h.getDestinationId());
			ps.setString(2, h.getName());
			ps.setBigDecimal(3, h.getPricePerNight());
			ps.setInt(4, h.getStarRating() != null ? h.getStarRating() : 3);
			ps.setBigDecimal(5, h.getUserRating() != null ? h.getUserRating() : BigDecimal.valueOf(4.0));
			ps.setBoolean(6, Boolean.TRUE.equals(h.getSwimmingPool()));
			ps.setBoolean(7, Boolean.TRUE.equals(h.getWifi()));
			ps.setBoolean(8, Boolean.TRUE.equals(h.getBreakfast()));
			ps.setInt(9, h.getRoomCapacity() != null ? h.getRoomCapacity() : 2);
			return ps;
		}, kh);
		Number key = kh.getKey();
		return key == null ? null : key.longValue();
	}

	public boolean delete(Long hotelId) {
		return jdbc.update("delete from hotels where hotel_id=?", hotelId) > 0;
	}

	public long count() {
		Long c = jdbc.queryForObject("select count(*) from hotels", Long.class);
		return c == null ? 0 : c;
	}

	public List<Map<String, Object>> findAllWithDestination(int limit) {
		String sql = """
				    SELECT h.hotel_id, h.destination_id, h.name, h.price_per_night, h.star_rating, h.user_rating,
				           h.swimming_pool, h.wifi, h.breakfast, h.room_capacity, d.name AS destination_name
				    FROM hotels h
				    INNER JOIN destinations d ON h.destination_id = d.destination_id
				    ORDER BY h.hotel_id DESC
				    LIMIT ?
				""";
		return jdbc.queryForList(sql, limit);
	}
}
