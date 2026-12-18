package com.travelassistant.controller;

import com.travelassistant.dao.UserDao;
import com.travelassistant.model.ActivityBooking;
import com.travelassistant.model.User;
import com.travelassistant.service.ActivityBookingService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/activity-bookings")
public class ActivityBookingController {

	private final ActivityBookingService svc;
	private final UserDao users;

	public ActivityBookingController(ActivityBookingService s, UserDao u) {
		svc = s;
		users = u;
	}

	public static class Req {
		@jakarta.validation.constraints.NotNull(message = "Activity ID is required")
		public Long activityId;
		@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
		public LocalDate activityDate;
		@jakarta.validation.constraints.Min(value = 1, message = "Quantity must be at least 1")
		@jakarta.validation.constraints.Max(value = 10, message = "Maximum 10 tickets per booking")
		public Integer quantity;
	}

	@PostMapping
	public ActivityBooking create(Authentication auth, @jakarta.validation.Valid @RequestBody Req r) {
		User u = users.findByUsername(auth.getName()).orElseThrow();
		LocalDate date = r.activityDate != null ? r.activityDate : LocalDate.now().plusDays(1);
		return svc.book(u.getUserId(), r.activityId, date, r.quantity == null ? 1 : r.quantity);
	}

	@GetMapping
	public List<ActivityBooking> mine(Authentication auth) {
		User u = users.findByUsername(auth.getName()).orElseThrow();
		return svc.mine(u.getUserId());
	}

	@PatchMapping("/{id}/cancel")
	public java.util.Map<String, Object> cancel(Authentication auth, @PathVariable Long id) {
		User u = users.findByUsername(auth.getName()).orElseThrow();
		boolean ok = svc.cancel(id, u.getUserId());
		return java.util.Map.of("cancelled", ok, "id", id);
	}
}