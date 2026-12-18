package com.travelassistant.controller;

import com.travelassistant.dao.UserDao;
import com.travelassistant.model.FlightBooking;
import com.travelassistant.model.User;
import com.travelassistant.service.FlightBookingService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/flight-bookings")
public class FlightBookingController {

	private final FlightBookingService service;
	private final UserDao users;

	public FlightBookingController(FlightBookingService s, UserDao u) {
		this.service = s;
		this.users = u;
	}

	public static class CreateFlightBookingReq {
		@jakarta.validation.constraints.NotNull(message = "Flight ID is required")
		public Long flightId;
		@jakarta.validation.constraints.Min(value = 1, message = "At least 1 passenger required")
		@jakarta.validation.constraints.Max(value = 9, message = "Maximum 9 passengers per booking")
		public Integer passengers;
	}

	@PostMapping
	public FlightBooking create(Authentication auth, @jakarta.validation.Valid @RequestBody CreateFlightBookingReq req) {
		User u = users.findByUsername(auth.getName()).orElseThrow();
		int pax = req.passengers == null ? 1 : req.passengers;
		return service.book(u.getUserId(), req.flightId, pax);
	}

	@GetMapping
	public List<FlightBooking> mine(Authentication auth) {
		User u = users.findByUsername(auth.getName()).orElseThrow();
		return service.mine(u.getUserId());
	}

	@PatchMapping("/{id}/cancel")
	public java.util.Map<String, Object> cancel(Authentication auth, @PathVariable Long id) {
		User u = users.findByUsername(auth.getName()).orElseThrow();
		boolean ok = service.cancel(id, u.getUserId());
		return java.util.Map.of("cancelled", ok, "id", id);
	}
}