package com.travelassistant.controller;

import com.travelassistant.dao.ActivityDao;
import com.travelassistant.dao.DestinationDao;
import com.travelassistant.dao.HotelDao;
import com.travelassistant.dto.Dtos;
import com.travelassistant.model.Activity;
import com.travelassistant.model.Hotel;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/agent")
@PreAuthorize("hasAnyRole('TRAVEL_AGENT', 'ADMIN')")
public class AgentController {
	private final HotelDao hotels;
	private final ActivityDao activities;
	private final DestinationDao destinations;

	public AgentController(HotelDao hotels, ActivityDao activities, DestinationDao destinations) {
		this.hotels = hotels;
		this.activities = activities;
		this.destinations = destinations;
	}

	@GetMapping("/stats")
	public Map<String, Object> stats() {
		return Map.of("destinations", destinations.findAll().size(), "hotels", hotels.count(), "activities",
				activities.count());
	}

	// ==================== HOTELS ====================
	@GetMapping("/hotels")
	public List<Map<String, Object>> getHotels(@RequestParam(defaultValue = "100") int limit) {
		return hotels.findAllWithDestination(limit);
	}

	@PostMapping("/hotels")
	public ResponseEntity<?> createHotel(@Valid @RequestBody Dtos.CreateHotelReq req) {
		Hotel h = new Hotel();
		h.setDestinationId(req.getDestinationId());
		h.setName(req.getName().trim());
		h.setPricePerNight(req.getPricePerNight());
		h.setStarRating(req.getStarRating() != null ? req.getStarRating() : 3);
		h.setUserRating(req.getUserRating() != null ? req.getUserRating() : BigDecimal.valueOf(4.0));
		h.setSwimmingPool(Boolean.TRUE.equals(req.getSwimmingPool()));
		h.setWifi(Boolean.TRUE.equals(req.getWifi()));
		h.setBreakfast(Boolean.TRUE.equals(req.getBreakfast()));
		h.setRoomCapacity(req.getRoomCapacity() != null ? req.getRoomCapacity() : 2);
		Long id = hotels.insert(h);
		return ResponseEntity.ok(Map.of("message", "Hotel added successfully", "hotelId", id));
	}

	@DeleteMapping("/hotels/{id}")
	public ResponseEntity<?> deleteHotel(@PathVariable Long id) {
		boolean ok = hotels.delete(id);
		if (ok) {
			return ResponseEntity.ok(Map.of("message", "Hotel #" + id + " deleted successfully"));
		}
		return ResponseEntity.status(404).body(Map.of("error", "Hotel not found"));
	}

	// ==================== ACTIVITIES ====================
	@GetMapping("/activities")
	public List<Map<String, Object>> getActivities(@RequestParam(defaultValue = "100") int limit) {
		return activities.findAllWithDestination(limit);
	}

	@PostMapping("/activities")
	public ResponseEntity<?> createActivity(@Valid @RequestBody Dtos.CreateActivityReq req) {
		Activity a = new Activity();
		a.setDestinationId(req.getDestinationId());
		a.setName(req.getName().trim());
		a.setCategory(
				req.getCategory() != null && !req.getCategory().isBlank() ? req.getCategory().trim() : "Sightseeing");
		a.setPrice(req.getPrice());
		a.setDurationHours(req.getDurationHours() != null ? req.getDurationHours() : 2);

		Long id = activities.insert(a);
		return ResponseEntity.ok(Map.of("message", "Activity added successfully", "activityId", id));
	}

	@DeleteMapping("/activities/{id}")
	public ResponseEntity<?> deleteActivity(@PathVariable Long id) {
		boolean ok = activities.delete(id);
		if (ok) {
			return ResponseEntity.ok(Map.of("message", "Activity #" + id + " deleted successfully"));
		}
		return ResponseEntity.status(404).body(Map.of("error", "Activity not found"));
	}
}
