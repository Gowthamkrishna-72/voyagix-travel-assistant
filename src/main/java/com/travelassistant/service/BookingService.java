package com.travelassistant.service;

import com.travelassistant.dao.*;
import com.travelassistant.dto.Dtos.CreateBookingReq;
import com.travelassistant.model.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Service
public class BookingService {

	private final BookingDao bookingDao;
	private final HotelDao hotelDao;
	private final FlightDao flightDao;
	private final ActivityDao activityDao;
	private final PaymentDao paymentDao;
	private final FlightBookingDao flightBookingDao;
	private final ActivityBookingDao activityBookingDao;

	public BookingService(BookingDao bookingDao, HotelDao hotelDao, FlightDao flightDao, ActivityDao activityDao,
			PaymentDao paymentDao, FlightBookingDao flightBookingDao, ActivityBookingDao activityBookingDao) {
		this.bookingDao = bookingDao;
		this.hotelDao = hotelDao;
		this.flightDao = flightDao;
		this.activityDao = activityDao;
		this.paymentDao = paymentDao;
		this.flightBookingDao = flightBookingDao;
		this.activityBookingDao = activityBookingDao;
	}

	@Transactional
	public Booking create(Long userId, CreateBookingReq r) {
		long nights = ChronoUnit.DAYS.between(r.getCheckIn(), r.getCheckOut());
		if (nights <= 0)
			throw new IllegalArgumentException("Check-out must be after check-in");

		Hotel h = hotelDao.findById(r.getHotelId())
				.orElseThrow(() -> new IllegalArgumentException("Hotel not found"));
		if (r.getDestinationId() != null && !h.getDestinationId().equals(r.getDestinationId())) {
			throw new IllegalArgumentException("Selected hotel does not belong to the chosen destination");
		}

		// Calculate rooms based on guests and capacity
		int guests = (r.getGuests() != null && r.getGuests() > 0) ? Math.min(20, r.getGuests()) : 1;
		int capacity = (h.getRoomCapacity() != null && h.getRoomCapacity() > 0) ? h.getRoomCapacity() : 2;
		int rooms = (guests + capacity - 1) / capacity; // CEIL division

		BigDecimal hotelCost = h.getPricePerNight().multiply(BigDecimal.valueOf(nights))
				.multiply(BigDecimal.valueOf(rooms));

		// Flight Cost
		BigDecimal flightCost = BigDecimal.ZERO;
		Flight f = null;
		int passengers = 1;
		if (r.getFlightId() != null) {
			f = flightDao.findById(r.getFlightId()).orElseThrow(() -> new RuntimeException("Flight not found"));
			passengers = r.getFlightPassengers() != null ? Math.min(9, Math.max(1, r.getFlightPassengers())) : 1;
			flightCost = f.getPrice().multiply(BigDecimal.valueOf(passengers));
		}

		// Activity Cost
		BigDecimal activityCost = BigDecimal.ZERO;
		List<Long> actIds = r.getActivityIds() != null ? r.getActivityIds() : new ArrayList<>();
		List<LocalDate> actDates = r.getActivityDates() != null ? r.getActivityDates() : new ArrayList<>();
		List<Integer> actQtys = r.getActivityQuantities() != null ? r.getActivityQuantities() : new ArrayList<>();

		for (int i = 0; i < actIds.size(); i++) {
			Activity a = activityDao.findById(actIds.get(i))
					.orElseThrow(() -> new RuntimeException("Activity not found"));
			LocalDate d = i < actDates.size() && actDates.get(i) != null ? actDates.get(i) : r.getCheckIn();
			if (d.isBefore(r.getCheckIn()) || d.isAfter(r.getCheckOut()))
				throw new RuntimeException("Activity date must be between check-in and check-out");
			int qty = i < actQtys.size() && actQtys.get(i) != null ? Math.min(10, Math.max(1, actQtys.get(i))) : 1;
			activityCost = activityCost.add(a.getPrice().multiply(BigDecimal.valueOf(qty)));
		}

		// Create Booking
		Booking booking = new Booking();
		booking.setUserId(userId);
		booking.setDestinationId(r.getDestinationId());
		booking.setHotelId(r.getHotelId());
		booking.setCheckIn(r.getCheckIn());
		booking.setCheckOut(r.getCheckOut());
		booking.setHotelSubtotal(hotelCost);
		booking.setTotalAmount(hotelCost.add(flightCost).add(activityCost));
		booking.setStatus("CONFIRMED");
		booking.setGuests(guests);
		booking.setRooms(rooms);

		Long bookingId = bookingDao.insert(booking);
		booking.setBookingId(bookingId);

		// Save Flight Booking
		if (f != null) {
			FlightBooking fb = new FlightBooking();
			fb.setBookingId(bookingId);
			fb.setUserId(userId);
			fb.setFlightId(f.getFlightId());
			fb.setDepartureDate(f.getDepartureTime() != null ? f.getDepartureTime().toLocalDate() : r.getCheckIn());
			fb.setPassengers(passengers);
			fb.setTotalAmount(flightCost);
			fb.setStatus("CONFIRMED");
			flightBookingDao.insert(fb);
		}

		// Save Activity Bookings
		for (int i = 0; i < actIds.size(); i++) {
			Activity a = activityDao.findById(actIds.get(i)).orElseThrow();
			LocalDate d = i < actDates.size() && actDates.get(i) != null ? actDates.get(i) : r.getCheckIn();
			int qty = i < actQtys.size() && actQtys.get(i) != null ? Math.min(10, Math.max(1, actQtys.get(i))) : 1;

			ActivityBooking ab = new ActivityBooking();
			ab.setBookingId(bookingId);
			ab.setUserId(userId);
			ab.setActivityId(a.getActivityId());
			ab.setActivityDate(d);
			ab.setQuantity(qty);
			ab.setTotalAmount(a.getPrice().multiply(BigDecimal.valueOf(qty)));
			ab.setStatus("CONFIRMED");
			activityBookingDao.insert(ab);
		}

		boolean hasFlight = (f != null);
		boolean hasActivity = !actIds.isEmpty();
		boolean isFullCombo = hasFlight || hasActivity;
		String refType = isFullCombo ? "COMBO" : "HOTEL";

		Payment p = new Payment();
		p.setBookingId(bookingId); // the parent booking row
		p.setFlightBookingId(null); // combo payments don't link to individual flight rows
		p.setActivityBookingId(null); // combo payments don't link to individual activity rows
		p.setReferenceType(refType); // "HOTEL" (no add-ons) or "COMBO" (with add-ons)
		p.setAmount(booking.getTotalAmount());
		p.setMethod("SIMULATED");
		p.setCardLastFourDigitsEncrypted("****1234");
		p.setStatus("PAID");
		paymentDao.insert(p);

		return booking;
	}

	@Transactional
	public boolean cancel(Long bookingId, Long userId) {
		int updated = bookingDao.updateStatus(bookingId, userId, "CANCELLED");
		if (updated == 0)
			return false;

		// Cascade to children
		flightBookingDao.cancelByBookingId(bookingId);
		activityBookingDao.cancelByBookingId(bookingId);

		// Look up the original payment(s) for this booking
		List<Payment> originals = paymentDao.findByBookingId(bookingId);
		boolean alreadyRefunded = originals.stream().anyMatch(p -> "REFUNDED".equals(p.getStatus()));
		if (alreadyRefunded)
			return true;

		BigDecimal refundAmount = originals.stream().filter(p -> "PAID".equals(p.getStatus())).map(Payment::getAmount)
				.reduce(BigDecimal.ZERO, BigDecimal::add);

		if (refundAmount.compareTo(BigDecimal.ZERO) > 0) {
			// Copy the reference_type from the original (HOTEL or COMBO)
			String originalType = originals.stream().filter(p -> "PAID".equals(p.getStatus()))
					.map(Payment::getReferenceType).findFirst().orElse("COMBO");

			Payment refund = new Payment();
			refund.setBookingId(bookingId);
			refund.setFlightBookingId(null);
			refund.setActivityBookingId(null);
			refund.setReferenceType(originalType);
			refund.setAmount(refundAmount);
			refund.setMethod("REFUND");
			refund.setCardLastFourDigitsEncrypted("****1234");
			refund.setStatus("REFUNDED");
			paymentDao.insert(refund);
		}
		return true;
	}

	public List<Booking> userBookings(Long userId) {
		List<Booking> list = bookingDao.findByUserId(userId);
		for (Booking b : list) {
			b.setFlights(flightBookingDao.findByBookingId(b.getBookingId()));
			b.setActivities(activityBookingDao.findByBookingId(b.getBookingId()));
			hotelDao.findById(b.getHotelId()).ifPresent(h -> b.setHotelName(h.getName()));
		}
		return list;
	}
}