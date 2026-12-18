package com.travelassistant.controller;

import com.travelassistant.dao.PaymentDao;
import com.travelassistant.dao.UserDao;
import com.travelassistant.model.Booking;
import com.travelassistant.model.FlightBooking;
import com.travelassistant.model.ActivityBooking;
import com.travelassistant.model.Payment;
import com.travelassistant.model.User;
import com.travelassistant.security.SecurityService;
import com.travelassistant.service.BookingService;
import com.travelassistant.service.FlightBookingService;
import com.travelassistant.service.ActivityBookingService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

	private final PaymentDao payments;
	private final UserDao users;
	private final SecurityService security;
	private final BookingService bookingService;
	private final FlightBookingService flightBookingService;
	private final ActivityBookingService activityBookingService;

	public PaymentController(PaymentDao p, UserDao u, SecurityService s, BookingService b, FlightBookingService fb,
			ActivityBookingService ab) {
		this.payments = p;
		this.users = u;
		this.security = s;
		this.bookingService = b;
		this.flightBookingService = fb;
		this.activityBookingService = ab;
	}

	@GetMapping
	public List<Payment> all(Authentication auth) {
		User u = users.findByUsername(auth.getName()).orElseThrow();

		boolean isAdmin = security.dacAllowed(u.getRole(), "VIEW_PAYMENTS")
				&& security.macAllowed(u.getClearance(), SecurityService.Classification.TOP_SECRET);
		if (isAdmin)
			return payments.findAll();

		List<Long> comboIds = bookingService.userBookings(u.getUserId()).stream().map(Booking::getBookingId)
				.collect(Collectors.toList());
		List<Long> flightIds = flightBookingService.mine(u.getUserId()).stream().map(FlightBooking::getFlightBookingId)
				.collect(Collectors.toList());
		List<Long> activityIds = activityBookingService.mine(u.getUserId()).stream()
				.map(ActivityBooking::getActivityBookingId).collect(Collectors.toList());

		List<Payment> visible = new ArrayList<>();
		for (Payment p : payments.findAll()) {
			if (p.getBookingId() != null && comboIds.contains(p.getBookingId())) {
				visible.add(p);
			} else if (p.getFlightBookingId() != null && flightIds.contains(p.getFlightBookingId())) {
				visible.add(p);
			} else if (p.getActivityBookingId() != null && activityIds.contains(p.getActivityBookingId())) {
				visible.add(p);
			}
		}
		return visible;
	}

	@GetMapping("/booking/{bookingId}")
	public List<Payment> forBooking(Authentication auth, @PathVariable Long bookingId) {
		User u = users.findByUsername(auth.getName()).orElseThrow();
		boolean isAdmin = security.dacAllowed(u.getRole(), "VIEW_PAYMENTS")
				&& security.macAllowed(u.getClearance(), SecurityService.Classification.TOP_SECRET);
		if (!isAdmin) {
			boolean owns = bookingService.userBookings(u.getUserId()).stream()
					.anyMatch(b -> b.getBookingId().equals(bookingId));
			if (!owns)
				throw new org.springframework.security.access.AccessDeniedException("Access denied");
		}
		return payments.findByBookingId(bookingId);
	}
}