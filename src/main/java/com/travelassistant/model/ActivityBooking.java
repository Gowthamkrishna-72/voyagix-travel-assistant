package com.travelassistant.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class ActivityBooking {
	private Long activityBookingId;
	private Long bookingId;
	private Long userId;
	private Long activityId;
	private LocalDate activityDate;
	private Integer quantity;
	private BigDecimal totalAmount;
	private String status;
	private LocalDateTime createdAt;
	// transient fields
	private String activityName;
	private String activityCategory;
	private Integer activityDurationHours;
	private String destinationName;

	public ActivityBooking() {
	}

	public Long getActivityBookingId() {
		return activityBookingId;
	}

	public void setActivityBookingId(Long activityBookingId) {
		this.activityBookingId = activityBookingId;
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

	public void setUserId(Long v) {
		userId = v;
	}

	public Long getActivityId() {
		return activityId;
	}

	public void setActivityId(Long v) {
		activityId = v;
	}

	public LocalDate getActivityDate() {
		return activityDate;
	}

	public void setActivityDate(LocalDate v) {
		activityDate = v;
	}

	public Integer getQuantity() {
		return quantity;
	}

	public void setQuantity(Integer v) {
		quantity = v;
	}

	public BigDecimal getTotalAmount() {
		return totalAmount;
	}

	public void setTotalAmount(BigDecimal v) {
		totalAmount = v;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String v) {
		status = v;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime v) {
		createdAt = v;
	}

	public String getActivityName() {
		return activityName;
	}

	public void setActivityName(String activityName) {
		this.activityName = activityName;
	}

	public String getActivityCategory() {
		return activityCategory;
	}

	public void setActivityCategory(String activityCategory) {
		this.activityCategory = activityCategory;
	}

	public Integer getActivityDurationHours() {
		return activityDurationHours;
	}

	public void setActivityDurationHours(Integer activityDurationHours) {
		this.activityDurationHours = activityDurationHours;
	}

	public String getDestinationName() {
		return destinationName;
	}

	public void setDestinationName(String destinationName) {
		this.destinationName = destinationName;
	}
}
