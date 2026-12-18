package com.travelassistant.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Payment {
	private Long paymentId;
	private Long bookingId;
	private Long flightBookingId;
	private Long activityBookingId;
	private BigDecimal amount;
	private String method;
	private String referenceType;
	private String cardLastFourDigitsEncrypted;
	private String status;
	private LocalDateTime paidAt;

	public Payment() {
	}

	public Long getPaymentId() {
		return paymentId;
	}

	public void setPaymentId(Long paymentId) {
		this.paymentId = paymentId;
	}

	public Long getBookingId() {
		return bookingId;
	}

	public void setBookingId(Long bookingId) {
		this.bookingId = bookingId;
	}

	public Long getFlightBookingId() {
		return flightBookingId;
	}

	public void setFlightBookingId(Long flightBookingId) {
		this.flightBookingId = flightBookingId;
	}

	public Long getActivityBookingId() {
		return activityBookingId;
	}

	public void setActivityBookingId(Long activityBookingId) {
		this.activityBookingId = activityBookingId;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}

	public String getMethod() {
		return method;
	}

	public void setMethod(String method) {
		this.method = method;
	}

	public String getReferenceType() {
		return referenceType;
	}

	public void setReferenceType(String referenceType) {
		this.referenceType = referenceType;
	}

	public String getCardLastFourDigitsEncrypted() {
		return cardLastFourDigitsEncrypted;
	}

	public void setCardLastFourDigitsEncrypted(String cardLastFourDigitsEncrypted) {
		this.cardLastFourDigitsEncrypted = cardLastFourDigitsEncrypted;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public LocalDateTime getPaidAt() {
		return paidAt;
	}

	public void setPaidAt(LocalDateTime paidAt) {
		this.paidAt = paidAt;
	}
}
