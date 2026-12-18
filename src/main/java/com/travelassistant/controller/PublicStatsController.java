package com.travelassistant.controller;

import com.travelassistant.dao.ActivityDao;
import com.travelassistant.dao.DestinationDao;
import com.travelassistant.dao.FlightDao;
import com.travelassistant.dao.HotelDao;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/public")
public class PublicStatsController {

	private final DestinationDao destinations;
	private final HotelDao hotels;
	private final FlightDao flights;
	private final ActivityDao activities;
	private final JdbcTemplate jdbc;

	public PublicStatsController(DestinationDao d, HotelDao h, FlightDao f, ActivityDao a, JdbcTemplate jdbc) {
		this.destinations = d;
		this.hotels = h;
		this.flights = f;
		this.activities = a;
		this.jdbc = jdbc;
	}

	@GetMapping("/stats")
	public Map<String, Object> stats() {
		return Map.of("destinations", destinations.findAll().size(), "hotels", hotels.count(), "flights",
				flights.count(), "activities", activities.count());
	}

	@GetMapping("/health")
	public ResponseEntity<Map<String, String>> health() {
		try {
			jdbc.queryForObject("SELECT 1", Integer.class);
			return ResponseEntity.ok(Map.of("status", "UP", "database", "UP"));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
					.body(Map.of("status", "DOWN", "database", "DOWN"));
		}
	}
}
