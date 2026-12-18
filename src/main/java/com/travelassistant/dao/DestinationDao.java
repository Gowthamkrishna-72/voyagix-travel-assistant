package com.travelassistant.dao;

import com.travelassistant.model.Destination;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public class DestinationDao {
	private final JdbcTemplate jdbc;

	public DestinationDao(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	public List<Destination> findAll() {
		return jdbc.query("select * from destinations order by destination_id", JdbcRowMappers.DESTINATION);
	}

	public List<Destination> findByRegion(String region) {
		return jdbc.query("select * from destinations where region=?", JdbcRowMappers.DESTINATION, region);
	}

	public List<Destination> findByNameContainingIgnoreCase(String name) {
		return jdbc.query("select * from destinations where lower(name) like lower(?)", JdbcRowMappers.DESTINATION,
				"%" + name + "%");
	}

	public Optional<Destination> findById(Long id) {
		List<Destination> list = jdbc.query("select * from destinations where destination_id=?",
				JdbcRowMappers.DESTINATION, id);
		return list.stream().findFirst();
	}
}
