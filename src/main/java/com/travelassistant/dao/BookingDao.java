package com.travelassistant.dao;

import com.travelassistant.model.Booking;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;


@Repository
public class BookingDao {
	private final JdbcTemplate jdbc;

	public BookingDao(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	public List<Booking> findByUserId(Long userId) {
		return jdbc.query("select * from bookings where user_id=? order by booking_id desc", JdbcRowMappers.BOOKING, userId);
	}

	public List<Booking> findAll() {
		return jdbc.query("select * from bookings order by booking_id", JdbcRowMappers.BOOKING);
	}

	public long count() {
		Long c = jdbc.queryForObject("select count(*) from bookings", Long.class);
		return c == null ? 0 : c;
	}

	public java.math.BigDecimal totalRevenue() {
		java.math.BigDecimal rev = jdbc.queryForObject(
				"select coalesce(sum(total_amount), 0) from bookings where status <> 'CANCELLED'",
				java.math.BigDecimal.class);
		return rev == null ? java.math.BigDecimal.ZERO : rev;
	}

	public Long insert(Booking b) {
		String sql = "insert into bookings(user_id, destination_id, hotel_id, check_in, check_out, hotel_subtotal, total_amount, status, guests, rooms) values(?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
		KeyHolder kh = new GeneratedKeyHolder();
		jdbc.update((Connection con) -> {
			PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
			ps.setLong(1, b.getUserId());
			ps.setLong(2, b.getDestinationId());
			ps.setLong(3, b.getHotelId());
			ps.setDate(4, Date.valueOf(b.getCheckIn()));
			ps.setDate(5, Date.valueOf(b.getCheckOut()));
			ps.setBigDecimal(6, b.getHotelSubtotal());
			ps.setBigDecimal(7, b.getTotalAmount());
			ps.setString(8, b.getStatus());
			ps.setInt(9, b.getGuests() != null ? b.getGuests() : 1);
			ps.setInt(10, b.getRooms() != null ? b.getRooms() : 1);
			return ps;
		}, kh);
		Number key = kh.getKey();
		return key == null ? null : key.longValue();
	}

	public int updateStatus(Long bookingId, Long userId, String status) {
		return jdbc.update("update bookings set status = ? where booking_id = ? and user_id = ?", status, bookingId,
				userId);
	}
}
