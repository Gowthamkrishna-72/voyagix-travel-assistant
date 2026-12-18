package com.travelassistant.controller;

import com.travelassistant.dao.*;
import com.travelassistant.model.*;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/public")
public class PublicController {
	private final DestinationDao destinations;
	private final HotelDao hotels;
	private final ActivityDao activities;
	private final FlightDao flights;

	public PublicController(DestinationDao d, HotelDao h, ActivityDao a, FlightDao f) {
		this.destinations = d;
		this.hotels = h;
		this.activities = a;
		this.flights = f;
	}

	@GetMapping("/destinations")
	public List<Destination> destinations() {
		return destinations.findAll();
	}

	@GetMapping("/hotels")
	public List<Hotel> hotels(@RequestParam(required = false) Long destinationId,
			@RequestParam(required = false) BigDecimal maxPrice, @RequestParam(required = false) Integer minStars,
			@RequestParam(required = false) Boolean pool, @RequestParam(required = false) Boolean wifi,
			@RequestParam(required = false) Boolean breakfast) {
		return hotels.search(destinationId, maxPrice, minStars, pool, wifi, breakfast);
	}

	@GetMapping("/activities/{destId}")
	public List<Activity> activities(@PathVariable Long destId) {
		return activities.findByDestinationId(destId);
	}

	@GetMapping("/flights/{destId}")
	public List<Flight> flights(@PathVariable Long destId) {
		return flights.findByDestinationId(destId);
	}
}
