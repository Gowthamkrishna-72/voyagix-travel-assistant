package com.travelassistant.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class FlightBooking {
	private Long flightBookingId;
	private Long bookingId;
	private Long userId;
	private Long flightId;
	private LocalDate departureDate;
	private Integer passengers;
	private BigDecimal totalAmount;
	private String status;
	private LocalDateTime createdAt;
	// transient fields
	private String flightAirline;
	private String flightDepartureCity;
	private String flightDestinationName;
	private String flightDepartureTime;

	public FlightBooking() {
	}

	public Long getFlightBookingId() {
		return flightBookingId;
	}

	public void setFlightBookingId(Long flightBookingId) {
		this.flightBookingId = flightBookingId;
	}

	public Long getBookingId() {
		return bookingId;
	}

	public void setBookingId(Long bookingId) {
		this.bookingId = bookingId;
	}

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public Long getFlightId() {
		return flightId;
	}

	public void setFlightId(Long flightId) {
		this.flightId = flightId;
	}

	public LocalDate getDepartureDate() {
		return departureDate;
	}

	public void setDepartureDate(LocalDate departureDate) {
		this.departureDate = departureDate;
	}

	public Integer getPassengers() {
		return passengers;
	}

	public void setPassengers(Integer passengers) {
		this.passengers = passengers;
	}

	public BigDecimal getTotalAmount() {
		return totalAmount;
	}

	public void setTotalAmount(BigDecimal totalAmount) {
		this.totalAmount = totalAmount;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public String getFlightAirline() {
		return flightAirline;
	}

	public void setFlightAirline(String flightAirline) {
		this.flightAirline = flightAirline;
	}

	public String getFlightDepartureCity() {
		return flightDepartureCity;
	}

	public void setFlightDepartureCity(String flightDepartureCity) {
		this.flightDepartureCity = flightDepartureCity;
	}

	public String getFlightDestinationName() {
		return flightDestinationName;
	}

	public void setFlightDestinationName(String flightDestinationName) {
		this.flightDestinationName = flightDestinationName;
	}

	public String getFlightDepartureTime() {
		return flightDepartureTime;
	}

	public void setFlightDepartureTime(String flightDepartureTime) {
		this.flightDepartureTime = flightDepartureTime;
	}
}
