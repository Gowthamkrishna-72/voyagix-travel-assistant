package com.travelassistant.controller;

import com.travelassistant.dao.ActivityDao;
import com.travelassistant.dao.DestinationDao;
import com.travelassistant.dao.FlightDao;
import com.travelassistant.dao.HotelDao;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/public/stats")
public class PublicStatsController {

	private final DestinationDao destinations;
	private final HotelDao hotels;
	private final FlightDao flights;
	private final ActivityDao activities;

	public PublicStatsController(DestinationDao d, HotelDao h, FlightDao f, ActivityDao a) {
		this.destinations = d;
		this.hotels = h;
		this.flights = f;
		this.activities = a;
	}

	@GetMapping
	public Map<String, Object> stats() {
		return Map.of("destinations", destinations.findAll().size(), "hotels", hotels.count(), "flights",
				flights.count(), "activities", activities.count());
	}
}