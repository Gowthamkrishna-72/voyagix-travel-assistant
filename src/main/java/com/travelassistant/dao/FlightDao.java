package com.travelassistant.dao;

import com.travelassistant.model.Flight;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class FlightDao {
	private final JdbcTemplate jdbc;

	public FlightDao(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	public List<Flight> findByDestinationId(Long destId) {
		return jdbc.query("select * from flights where destination_id=?", JdbcRowMappers.FLIGHT, destId);
	}

	public Optional<Flight> findById(Long id) {
		List<Flight> list = jdbc.query("select * from flights where flight_id=?", JdbcRowMappers.FLIGHT, id);
		return list.stream().findFirst();
	}

	public Long insert(Flight f) {
		String sql = "insert into flights(destination_id, airline, departure_city, price, departure_time) values(?,?,?,?,?)";
		org.springframework.jdbc.support.KeyHolder kh = new org.springframework.jdbc.support.GeneratedKeyHolder();
		jdbc.update((java.sql.Connection con) -> {
			java.sql.PreparedStatement ps = con.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS);
			ps.setLong(1, f.getDestinationId());
			ps.setString(2, f.getAirline());
			ps.setString(3, f.getDepartureCity());
			ps.setBigDecimal(4, f.getPrice());
			ps.setTimestamp(5, f.getDepartureTime() != null ? java.sql.Timestamp.valueOf(f.getDepartureTime())
					: java.sql.Timestamp.valueOf(java.time.LocalDateTime.now()));
			return ps;
		}, kh);
		Number key = kh.getKey();
		return key == null ? null : key.longValue();
	}

	public boolean delete(Long flightId) {
		return jdbc.update("delete from flights where flight_id=?", flightId) > 0;
	}

	public long count() {
		Long c = jdbc.queryForObject("select count(*) from flights", Long.class);
		return c == null ? 0 : c;
	}

	public List<Map<String, Object>> findAllWithDestination(int limit) {
		String sql = """
				    select f.flight_id, f.destination_id, f.airline, f.departure_city, f.price, f.departure_time, d.name as destination_name
				    from flights f
				    inner join destinations d on f.destination_id = d.destination_id
				    order by f.flight_id desc
				    limit ?
				""";
		return jdbc.queryForList(sql, limit);
	}

	public List<Map<String, Object>> searchFlights(String destinationName, String departureCity, BigDecimal maxPrice) {
		StringBuilder sql = new StringBuilder("""
				select f.flight_id, f.destination_id, f.airline, f.departure_city, f.price, f.departure_time, d.name as destination_name
				from flights f
				inner join destinations d on f.destination_id = d.destination_id
				where 1=1
				""");
		List<Object> params = new ArrayList<>();
		if (destinationName != null && !destinationName.isBlank()) {
			sql.append(" and lower(d.name) like lower(?)");
			params.add("%" + destinationName.trim() + "%");
		}
		if (departureCity != null && !departureCity.isBlank()) {
			sql.append(" and lower(f.departure_city) like lower(?)");
			params.add("%" + departureCity.trim() + "%");
		}
		if (maxPrice != null) {
			sql.append(" and f.price <= ?");
			params.add(maxPrice);
		}
		sql.append(" order by f.price asc limit 50");
		return jdbc.queryForList(sql.toString(), params.toArray());
	}
}
