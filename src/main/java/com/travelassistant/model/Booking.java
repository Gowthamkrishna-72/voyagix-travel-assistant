package com.travelassistant.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Booking {
	private Long bookingId;
	private Long userId;
	private Long destinationId;
	private Long hotelId;
	private LocalDate checkIn;
	private LocalDate checkOut;
	private Integer guests;
	private Integer rooms;
	private BigDecimal hotelSubtotal;
	private BigDecimal totalAmount;
	private String status;
	private LocalDateTime createdAt;
	private java.util.List<FlightBooking> flights = new java.util.ArrayList<>();
	private java.util.List<ActivityBooking> activities = new java.util.ArrayList<>();
	// transient field
	private String hotelName;

	public Booking() {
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

	public Long getDestinationId() {
		return destinationId;
	}

	public void setDestinationId(Long destinationId) {
		this.destinationId = destinationId;
	}

	public Long getHotelId() {
		return hotelId;
	}

	public void setHotelId(Long hotelId) {
		this.hotelId = hotelId;
	}

	public LocalDate getCheckIn() {
		return checkIn;
	}

	public void setCheckIn(LocalDate checkIn) {
		this.checkIn = checkIn;
	}

	public LocalDate getCheckOut() {
		return checkOut;
	}

	public void setCheckOut(LocalDate checkOut) {
		this.checkOut = checkOut;
	}

	public Integer getGuests() {
		return guests;
	}

	public void setGuests(Integer guests) {
		this.guests = guests;
	}

	public Integer getRooms() {
		return rooms;
	}

	public void setRooms(Integer rooms) {
		this.rooms = rooms;
	}

	public BigDecimal getHotelSubtotal() {
		return hotelSubtotal;
	}

	public void setHotelSubtotal(BigDecimal hotelSubtotal) {
		this.hotelSubtotal = hotelSubtotal;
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

	public java.util.List<FlightBooking> getFlights() {
		return flights;
	}

	public void setFlights(java.util.List<FlightBooking> flights) {
		this.flights = flights;
	}

	public java.util.List<ActivityBooking> getActivities() {
		return activities;
	}

	public void setActivities(java.util.List<ActivityBooking> activities) {
		this.activities = activities;
	}

	public String getHotelName() {
		return hotelName;
	}

	public void setHotelName(String hotelName) {
		this.hotelName = hotelName;
	}
}
