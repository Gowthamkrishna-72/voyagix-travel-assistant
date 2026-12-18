package com.travelassistant.controller;

import com.travelassistant.model.Hotel;
import com.travelassistant.service.AnalyticsService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {
	private final AnalyticsService service;

	public AnalyticsController(AnalyticsService s) {
		this.service = s;
	}

	@GetMapping("/hotels-with-destination")
	public List<Map<String, Object>> hotelsWithDestination(@RequestParam(required = false) BigDecimal maxPrice,
			@RequestParam(required = false) Boolean pool) {
		return service.hotelsWithDestination(maxPrice, pool);
	}

	@GetMapping("/premium-hotels")
	public List<Hotel> premium() {
		return service.premiumHotels();
	}

	@GetMapping("/above-destination-average")
	public List<Hotel> aboveAvg() {
		return service.aboveDestinationAverage();
	}

	@GetMapping("/destinations-with-5star")
	public List<Map<String, Object>> fiveStar() {
		return service.destinationsWithFiveStar();
	}

	@GetMapping("/destination-stats")
	public List<Map<String, Object>> destStats() {
		return service.destinationStats();
	}

	@GetMapping("/user-spend")
	@PreAuthorize("hasRole('ADMIN')")
	public List<Map<String, Object>> userSpend() {
		return service.userSpendReport();
	}
}