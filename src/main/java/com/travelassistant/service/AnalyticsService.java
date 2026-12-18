package com.travelassistant.service;

import com.travelassistant.dao.HotelDao;
import com.travelassistant.model.Hotel;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;


@Service
public class AnalyticsService {
	private final HotelDao hotels;

	public AnalyticsService(HotelDao hotels) {
		this.hotels = hotels;
	}

	public List<Map<String, Object>> hotelsWithDestination(BigDecimal maxPrice, Boolean pool) {
		return hotels.findHotelsWithDestinationName(maxPrice, pool);
	}

	public List<Hotel> premiumHotels() {
		return hotels.findPremiumHotels();
	}

	public List<Hotel> aboveDestinationAverage() {
		return hotels.findAboveDestinationAverage();
	}

	public List<Map<String, Object>> destinationsWithFiveStar() {
		return hotels.findDestinationsWithFiveStar();
	}

	public List<Map<String, Object>> destinationStats() {
		return hotels.destinationStats();
	}

	public List<Map<String, Object>> userSpendReport() {
		return hotels.userSpendReport();
	}
}
