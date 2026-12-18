package com.travelassistant.controller;

import com.travelassistant.dao.*;
import com.travelassistant.dto.Dtos;
import com.travelassistant.model.Flight;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
	private final UserDao users;
	private final BookingDao bookings;
	private final FlightDao flights;
	private final HotelDao hotels;
	private final ActivityDao activities;

	public AdminController(UserDao u, BookingDao b, FlightDao f, HotelDao h, ActivityDao a) {
		this.users = u;
		this.bookings = b;
		this.flights = f;
		this.hotels = h;
		this.activities = a;
	}

	@GetMapping("/stats")
	@PreAuthorize("hasRole('ADMIN')")
	public Map<String, Object> stats() {
		return Map.of("users", users.count(), "bookings", bookings.count(), "flights", flights.count(), "hotels",
				hotels.count(), "activities", activities.count(), "revenue", bookings.totalRevenue());
	}

	@GetMapping("/flights")
	@PreAuthorize("hasRole('ADMIN')")
	public List<Map<String, Object>> getFlights(@RequestParam(defaultValue = "100") int limit) {
		return flights.findAllWithDestination(limit);
	}

	@PostMapping("/flights")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<?> createFlight(@Valid @RequestBody Dtos.CreateFlightReq req) {
		Flight f = new Flight();
		f.setDestinationId(req.getDestinationId());
		f.setAirline(req.getAirline().trim());
		f.setDepartureCity(req.getDepartureCity().trim());
		f.setPrice(req.getPrice());

		LocalDateTime depTime = LocalDateTime.now().plusDays(2).withHour(10).withMinute(0).withSecond(0);
		if (req.getDepartureTime() != null && !req.getDepartureTime().isBlank()) {
			try {
				depTime = LocalDateTime.parse(req.getDepartureTime().replace(" ", "T"));
			} catch (Exception ignored) {
				try {
					depTime = LocalDateTime.parse(req.getDepartureTime(),
							DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
				} catch (Exception ignored2) {
				}
			}
		}
		f.setDepartureTime(depTime);

		Long id = flights.insert(f);
		return ResponseEntity.ok(Map.of("message", "Flight added successfully", "flightId", id));
	}

	@DeleteMapping("/flights/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<?> deleteFlight(@PathVariable Long id) {
		boolean ok = flights.delete(id);
		if (ok) {
			return ResponseEntity.ok(Map.of("message", "Flight #" + id + " deleted successfully"));
		}
		return ResponseEntity.status(404).body(Map.of("error", "Flight not found"));
	}
}
