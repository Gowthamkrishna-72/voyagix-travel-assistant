package com.travelassistant.dao;

import com.travelassistant.model.*;

import java.sql.Date;
import java.sql.Timestamp;

import org.springframework.jdbc.core.RowMapper;

public final class JdbcRowMappers {
	private JdbcRowMappers() {
	}

	public static final RowMapper<User> USER = (rs, n) -> {
		User u = new User();
		u.setUserId(rs.getLong("user_id"));
		u.setUsername(rs.getString("username"));
		u.setPasswordHash(rs.getString("password_hash"));
		u.setFullName(rs.getString("full_name"));
		u.setEmail(rs.getString("email"));
		u.setPhoneEncrypted(rs.getString("phone_encrypted"));
		u.setAddressEncrypted(rs.getString("address_encrypted"));
		u.setRole(User.Role.valueOf(rs.getString("role")));
		u.setClearance(User.Clearance.valueOf(rs.getString("clearance")));
		u.setEnabled(rs.getBoolean("enabled"));
		if (rs.getTimestamp("created_at") != null) {
			u.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
		}
		return u;
	};
	public static final RowMapper<Destination> DESTINATION = (rs, n) -> {
		Destination d = new Destination();
		d.setDestinationId(rs.getLong("destination_id"));
		d.setName(rs.getString("name"));
		d.setState(rs.getString("state"));
		d.setCountry(rs.getString("country"));
		d.setRegion(rs.getString("region"));
		d.setDescription(rs.getString("description"));
		d.setAverageBudget(rs.getBigDecimal("average_budget"));
		d.setBestSeason(rs.getString("best_season"));
		d.setHasBeaches(rs.getBoolean("has_beaches"));
		return d;
	};
	public static final RowMapper<Hotel> HOTEL = (rs, n) -> {
		Hotel h = new Hotel();
		h.setHotelId(rs.getLong("hotel_id"));
		h.setDestinationId(rs.getLong("destination_id"));
		h.setName(rs.getString("name"));
		h.setPricePerNight(rs.getBigDecimal("price_per_night"));
		h.setStarRating(rs.getInt("star_rating"));
		h.setUserRating(rs.getBigDecimal("user_rating"));
		h.setSwimmingPool(rs.getBoolean("swimming_pool"));
		h.setWifi(rs.getBoolean("wifi"));
		h.setBreakfast(rs.getBoolean("breakfast"));
		h.setRoomCapacity(rs.getInt("room_capacity"));
		return h;
	};
	public static final RowMapper<Activity> ACTIVITY = (rs, n) -> {
		Activity a = new Activity();
		a.setActivityId(rs.getLong("activity_id"));
		a.setDestinationId(rs.getLong("destination_id"));
		a.setName(rs.getString("name"));
		a.setCategory(rs.getString("category"));
		a.setPrice(rs.getBigDecimal("price"));
		a.setDurationHours(rs.getInt("duration_hours"));
		return a;
	};
	public static final RowMapper<Flight> FLIGHT = (rs, n) -> {
		Flight f = new Flight();
		f.setFlightId(rs.getLong("flight_id"));
		f.setDestinationId(rs.getLong("destination_id"));
		f.setAirline(rs.getString("airline"));
		f.setDepartureCity(rs.getString("departure_city"));
		f.setPrice(rs.getBigDecimal("price"));
		if (rs.getTimestamp("departure_time") != null) {
			f.setDepartureTime(rs.getTimestamp("departure_time").toLocalDateTime());
		}
		return f;
	};
	public static final RowMapper<Booking> BOOKING = (rs, n) -> {
		Booking b = new Booking();
		b.setBookingId(rs.getLong("booking_id"));
		b.setUserId(rs.getLong("user_id"));
		b.setDestinationId(rs.getLong("destination_id"));
		b.setHotelId(rs.getLong("hotel_id"));
		java.sql.Date ci = rs.getDate("check_in");
		if (ci != null) {
			b.setCheckIn(ci.toLocalDate());
		}
		java.sql.Date co = rs.getDate("check_out");
		if (co != null) {
			b.setCheckOut(co.toLocalDate());
		}
		b.setGuests(rs.getInt("guests"));
		b.setRooms(rs.getInt("rooms"));
		b.setHotelSubtotal(rs.getBigDecimal("hotel_subtotal"));
		b.setTotalAmount(rs.getBigDecimal("total_amount"));

		b.setStatus(rs.getString("status"));
		if (rs.getTimestamp("created_at") != null) {
			b.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
		}
		return b;
	};
	public static final RowMapper<FlightBooking> FLIGHT_BOOKING = (rs, n) -> {
		FlightBooking fb = new FlightBooking();
		fb.setFlightBookingId(rs.getLong("flight_booking_id"));
		fb.setBookingId((Long) rs.getObject("booking_id"));
		fb.setUserId(rs.getLong("user_id"));
		fb.setFlightId(rs.getLong("flight_id"));
		Date d = rs.getDate("departure_date");
		if (d != null)
			fb.setDepartureDate(d.toLocalDate());
		fb.setPassengers(rs.getInt("passengers"));
		fb.setTotalAmount(rs.getBigDecimal("total_amount"));
		fb.setStatus(rs.getString("status"));
		Timestamp ts = rs.getTimestamp("created_at");
		if (ts != null)
			fb.setCreatedAt(ts.toLocalDateTime());
		return fb;
	};
	public static final RowMapper<ActivityBooking> ACTIVITY_BOOKING = (rs, n) -> {
		ActivityBooking ab = new ActivityBooking();
		ab.setActivityBookingId(rs.getLong("activity_booking_id"));
		ab.setBookingId((Long) rs.getObject("booking_id"));
		ab.setUserId(rs.getLong("user_id"));
		ab.setActivityId(rs.getLong("activity_id"));
		Date d = rs.getDate("activity_date");
		if (d != null)
			ab.setActivityDate(d.toLocalDate());
		ab.setQuantity(rs.getInt("quantity"));
		ab.setTotalAmount(rs.getBigDecimal("total_amount"));
		ab.setStatus(rs.getString("status"));
		Timestamp ts = rs.getTimestamp("created_at");
		if (ts != null)
			ab.setCreatedAt(ts.toLocalDateTime());
		return ab;
	};
	public static final RowMapper<Payment> PAYMENT = (rs, n) -> {
		Payment p = new Payment();
		p.setPaymentId(rs.getLong("payment_id"));
		p.setBookingId((Long) rs.getObject("booking_id"));
		p.setFlightBookingId((Long) rs.getObject("flight_booking_id"));
	    p.setActivityBookingId((Long) rs.getObject("activity_booking_id"));
		p.setAmount(rs.getBigDecimal("amount"));
		p.setMethod(rs.getString("method"));
		p.setReferenceType(rs.getString("reference_type"));
		p.setCardLastFourDigitsEncrypted(rs.getString("card_last_four_digits_encrypted"));
		p.setStatus(rs.getString("status"));
		if (rs.getTimestamp("paid_at") != null) {
			p.setPaidAt(rs.getTimestamp("paid_at").toLocalDateTime());
		}
		return p;
	};
}
