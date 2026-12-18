package com.travelassistant.dao;

import com.travelassistant.model.Payment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class PaymentDao {

    private final JdbcTemplate jdbc;
    public PaymentDao(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    public void insert(Payment p) {
        jdbc.update(
            "INSERT INTO payments (booking_id, flight_booking_id, activity_booking_id, " +
            "reference_type, amount, method, card_last_four_digits_encrypted, status) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
            p.getBookingId(),
            p.getFlightBookingId(),
            p.getActivityBookingId(),
            p.getReferenceType(),
            p.getAmount(),
            p.getMethod(),
            p.getCardLastFourDigitsEncrypted(),
            p.getStatus()
        );
    }

    public List<Payment> findAll() {
        return jdbc.query("SELECT * FROM payments ORDER BY payment_id", JdbcRowMappers.PAYMENT);
    }

    public List<Payment> findByBookingId(Long bookingId) {
        return jdbc.query("SELECT * FROM payments WHERE booking_id = ?",
                JdbcRowMappers.PAYMENT, bookingId);
    }

    public List<Payment> findByFlightBookingId(Long flightBookingId) {
        return jdbc.query("SELECT * FROM payments WHERE flight_booking_id = ?",
                JdbcRowMappers.PAYMENT, flightBookingId);
    }

    public List<Payment> findByActivityBookingId(Long activityBookingId) {
        return jdbc.query("SELECT * FROM payments WHERE activity_booking_id = ?",
                JdbcRowMappers.PAYMENT, activityBookingId);
    }
}