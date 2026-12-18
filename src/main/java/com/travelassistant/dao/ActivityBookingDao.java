package com.travelassistant.dao;

import com.travelassistant.model.ActivityBooking;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import java.sql.*;
import java.util.List;


@Repository
public class ActivityBookingDao {
	private final JdbcTemplate jdbc;

	public ActivityBookingDao(JdbcTemplate j) {
		jdbc = j;
	}

	public Long insert(ActivityBooking ab) {
		String sql = "insert into activity_bookings(booking_id, user_id, activity_id, activity_date, quantity, total_amount, status) values(?,?,?,?,?,?,?)";
		KeyHolder kh = new GeneratedKeyHolder();
		jdbc.update((Connection c) -> {
			PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
			if (ab.getBookingId() != null)
				ps.setLong(1, ab.getBookingId());
			else
				ps.setNull(1, java.sql.Types.BIGINT);
			ps.setLong(2, ab.getUserId());
			ps.setLong(3, ab.getActivityId());
			if (ab.getActivityDate() != null)
				ps.setDate(4, java.sql.Date.valueOf(ab.getActivityDate()));
			else
				ps.setNull(4, java.sql.Types.DATE);
			ps.setInt(5, ab.getQuantity() != null ? ab.getQuantity() : 1);
			if (ab.getTotalAmount() != null)
				ps.setBigDecimal(6, ab.getTotalAmount());
			else
				ps.setNull(6, java.sql.Types.DECIMAL);
			ps.setString(7, ab.getStatus());
			return ps;
		}, kh);
		Number key = kh.getKey();
		return key == null ? null : key.longValue();
	}

	public List<ActivityBooking> findByUserId(Long userId) {
		return jdbc.query(
				"select * from activity_bookings where user_id=? and booking_id is null order by activity_booking_id desc",
				JdbcRowMappers.ACTIVITY_BOOKING, userId);
	}

	public List<ActivityBooking> findByBookingId(Long bookingId) {
		return jdbc.query("select * from activity_bookings where booking_id=?", JdbcRowMappers.ACTIVITY_BOOKING,
				bookingId);
	}

	public int updateStatus(Long activityBookingId, Long userId, String status) {
		return jdbc.update("update activity_bookings set status=? where activity_booking_id=? and user_id=?", status,
				activityBookingId, userId);
	}

	public int cancelByBookingId(Long bookingId) {
		return jdbc.update("update activity_bookings set status = 'CANCELLED' where booking_id = ?", bookingId);
	}
}
