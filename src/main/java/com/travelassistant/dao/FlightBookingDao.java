package com.travelassistant.dao;

import com.travelassistant.model.FlightBooking;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import java.sql.*;
import java.util.List;


@Repository
public class FlightBookingDao {
	private final JdbcTemplate jdbc;

	public FlightBookingDao(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	public Long insert(FlightBooking fb) {
		String sql = "insert into flight_bookings(booking_id, user_id, flight_id, departure_date, passengers, total_amount, status) values(?,?,?,?,?,?,?)";
		KeyHolder kh = new GeneratedKeyHolder();
		jdbc.update((Connection c) -> {
			PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
			if (fb.getBookingId() != null)
				ps.setLong(1, fb.getBookingId());
			else
				ps.setNull(1, java.sql.Types.BIGINT);
			ps.setLong(2, fb.getUserId());
			ps.setLong(3, fb.getFlightId());
			if (fb.getDepartureDate() != null)
				ps.setDate(4, java.sql.Date.valueOf(fb.getDepartureDate()));
			else
				ps.setNull(4, java.sql.Types.DATE);
			ps.setInt(5, fb.getPassengers() != null ? fb.getPassengers() : 1);
			if (fb.getTotalAmount() != null)
				ps.setBigDecimal(6, fb.getTotalAmount());
			else
				ps.setNull(6, java.sql.Types.DECIMAL);
			ps.setString(7, fb.getStatus());
			return ps;
		}, kh);
		Number key = kh.getKey();
		return key == null ? null : key.longValue();
	}

	public List<FlightBooking> findByUserId(Long userId) {
		return jdbc.query(
				"select * from flight_bookings where user_id=? and booking_id is null order by flight_booking_id desc",
				JdbcRowMappers.FLIGHT_BOOKING, userId);
	}

	public List<FlightBooking> findByBookingId(Long bookingId) {
		return jdbc.query("select * from flight_bookings where booking_id = ?", JdbcRowMappers.FLIGHT_BOOKING,
				bookingId);
	}

	public int updateStatus(Long flightBookingId, Long userId, String status) {
		return jdbc.update("update flight_bookings set status=? where flight_booking_id=? and user_id=?", status,
				flightBookingId, userId);
	}

	public int cancelByBookingId(Long bookingId) {
		return jdbc.update("update flight_bookings set status = 'CANCELLED' where booking_id = ?", bookingId);
	}
}
