package com.travelassistant.controller;

import com.travelassistant.dao.UserDao;
import com.travelassistant.dto.Dtos.CreateBookingReq;
import com.travelassistant.model.Booking;
import com.travelassistant.model.User;
import com.travelassistant.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {
	private final BookingService bookingService;
	private final UserDao users;

	public BookingController(BookingService b, UserDao u) {
		this.bookingService = b;
		this.users = u;
	}

	@PostMapping
	public Booking create(Authentication auth, @Valid @RequestBody CreateBookingReq req) {
		User u = users.findByUsername(auth.getName()).orElseThrow();
		return bookingService.create(u.getUserId(), req);
	}

	@GetMapping
	public List<Booking> mine(Authentication auth) {
		User u = users.findByUsername(auth.getName()).orElseThrow();
		return bookingService.userBookings(u.getUserId());
	}

	@PatchMapping("/{id}/cancel")
	public java.util.Map<String, Object> cancel(Authentication auth, @PathVariable Long id) {
		User u = users.findByUsername(auth.getName()).orElseThrow();
		boolean ok = bookingService.cancel(id, u.getUserId());
		return java.util.Map.of("cancelled", ok, "id", id);
	}
}