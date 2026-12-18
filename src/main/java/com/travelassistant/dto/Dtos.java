package com.travelassistant.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;


public class Dtos {
	public static class RegisterReq {
		@NotBlank(message = "Username required")
		@Size(min = 3, max = 64)
		private String username;
		@NotBlank
		@Size(min = 6, message = "Password must be at least 6 characters")
		private String password;
		private String fullName;
		@Email
		private String email;
		@Pattern(regexp = "\\d{10}", message = "Phone must be 10 digits")
		private String phone;
		private String address;

		public String getUsername() {
			return username;
		}

		public void setUsername(String username) {
			this.username = username;
		}

		public String getPassword() {
			return password;
		}

		public void setPassword(String password) {
			this.password = password;
		}

		public String getFullName() {
			return fullName;
		}

		public void setFullName(String fullName) {
			this.fullName = fullName;
		}

		public String getEmail() {
			return email;
		}

		public void setEmail(String email) {
			this.email = email;
		}

		public String getPhone() {
			return phone;
		}

		public void setPhone(String phone) {
			this.phone = phone;
		}

		public String getAddress() {
			return address;
		}

		public void setAddress(String address) {
			this.address = address;
		}
	}

	public static class LoginReq {
		@NotBlank
		private String username;
		@NotBlank
		private String password;

		public String getUsername() {
			return username;
		}

		public void setUsername(String username) {
			this.username = username;
		}

		public String getPassword() {
			return password;
		}

		public void setPassword(String password) {
			this.password = password;
		}
	}

	public static class AuthRes {
		private String username;
		private String role;
		private Long userId;
		private String fullName;
		private String email;
		private String phone;
		private String address;

		public AuthRes() {
		}

		public AuthRes(String username, String role, Long userId) {
			this.username = username;
			this.role = role;
			this.userId = userId;
		}

		public String getUsername() {
			return username;
		}

		public void setUsername(String username) {
			this.username = username;
		}

		public String getRole() {
			return role;
		}

		public void setRole(String role) {
			this.role = role;
		}

		public Long getUserId() {
			return userId;
		}

		public void setUserId(Long userId) {
			this.userId = userId;
		}

		public String getFullName() {
			return fullName;
		}

		public void setFullName(String fullName) {
			this.fullName = fullName;
		}

		public String getEmail() {
			return email;
		}

		public void setEmail(String email) {
			this.email = email;
		}

		public String getPhone() {
			return phone;
		}

		public void setPhone(String phone) {
			this.phone = phone;
		}

		public String getAddress() {
			return address;
		}

		public void setAddress(String address) {
			this.address = address;
		}
	}

	public static class CreateBookingReq {
		@NotNull
		private Long destinationId;
		@NotNull
		private Long hotelId;
		private Long flightId;
		private Integer flightPassengers;
		private List<Long> activityIds;
		private List<LocalDate> activityDates;
		private List<Integer> activityQuantities;
		private Integer guests; // ★ NEW
		@NotNull
		private LocalDate checkIn;
		@NotNull
		private LocalDate checkOut;

		// Getters and Setters...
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

		public Long getFlightId() {
			return flightId;
		}

		public void setFlightId(Long flightId) {
			this.flightId = flightId;
		}

		public Integer getFlightPassengers() {
			return flightPassengers;
		}

		public void setFlightPassengers(Integer flightPassengers) {
			this.flightPassengers = flightPassengers;
		}

		public List<Long> getActivityIds() {
			return activityIds;
		}

		public void setActivityIds(List<Long> activityIds) {
			this.activityIds = activityIds;
		}

		public List<LocalDate> getActivityDates() {
			return activityDates;
		}

		public void setActivityDates(List<LocalDate> activityDates) {
			this.activityDates = activityDates;
		}

		public List<Integer> getActivityQuantities() {
			return activityQuantities;
		}

		public void setActivityQuantities(List<Integer> activityQuantities) {
			this.activityQuantities = activityQuantities;
		}

		public Integer getGuests() {
			return guests;
		}

		public void setGuests(Integer guests) {
			this.guests = guests;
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
	}

	public static class AiQueryReq {
		@NotBlank
		private String message;

		public String getMessage() {
			return message;
		}

		public void setMessage(String message) {
			this.message = message;
		}
	}

	public static class AiQueryRes {
		private String reply;
		private Object data;
		private String intent;
		private boolean denied;

		public String getReply() {
			return reply;
		}

		public void setReply(String reply) {
			this.reply = reply;
		}

		public Object getData() {
			return data;
		}

		public void setData(Object data) {
			this.data = data;
		}

		public String getIntent() {
			return intent;
		}

		public void setIntent(String intent) {
			this.intent = intent;
		}

		public boolean isDenied() {
			return denied;
		}

		public void setDenied(boolean denied) {
			this.denied = denied;
		}
	}

	public static class UpdateProfileReq {
		private String fullName;
		private String email;
		@Pattern(regexp = "\\d{10}", message = "Phone must be 10 digits")
		private String phone;
		private String address;

		public String getFullName() {
			return fullName;
		}

		public void setFullName(String fullName) {
			this.fullName = fullName;
		}

		public String getEmail() {
			return email;
		}

		public void setEmail(String email) {
			this.email = email;
		}

		public String getPhone() {
			return phone;
		}

		public void setPhone(String phone) {
			this.phone = phone;
		}

		public String getAddress() {
			return address;
		}

		public void setAddress(String address) {
			this.address = address;
		}
	}

	public static class CreateFlightReq {
		@NotNull(message = "Destination ID is required")
		private Long destinationId;
		@NotBlank(message = "Airline name is required")
		private String airline;
		@NotBlank(message = "Departure city is required")
		private String departureCity;
		@NotNull(message = "Price is required")
		@DecimalMin(value = "1.00", message = "Price must be at least 1")
		private BigDecimal price;
		private String departureTime;

		public Long getDestinationId() {
			return destinationId;
		}

		public void setDestinationId(Long destinationId) {
			this.destinationId = destinationId;
		}

		public String getAirline() {
			return airline;
		}

		public void setAirline(String airline) {
			this.airline = airline;
		}

		public String getDepartureCity() {
			return departureCity;
		}

		public void setDepartureCity(String departureCity) {
			this.departureCity = departureCity;
		}

		public BigDecimal getPrice() {
			return price;
		}

		public void setPrice(BigDecimal price) {
			this.price = price;
		}

		public String getDepartureTime() {
			return departureTime;
		}

		public void setDepartureTime(String departureTime) {
			this.departureTime = departureTime;
		}
	}

	public static class CreateHotelReq {
		@NotNull(message = "Destination ID is required")
		private Long destinationId;
		@NotBlank(message = "Hotel name is required")
		private String name;
		@NotNull(message = "Price per night is required")
		@DecimalMin(value = "1.00", message = "Price must be at least 1")
		private BigDecimal pricePerNight;
		@Min(1)
		@Max(5)
		private Integer starRating = 3;
		@DecimalMin("1.0")
		@DecimalMax("5.0")
		private BigDecimal userRating = BigDecimal.valueOf(4.0);
		private Boolean swimmingPool = false;
		private Boolean wifi = true;
		private Boolean breakfast = false;
		private Integer roomCapacity = 2;

		public Long getDestinationId() {
			return destinationId;
		}

		public void setDestinationId(Long destinationId) {
			this.destinationId = destinationId;
		}

		public String getName() {
			return name;
		}

		public void setName(String name) {
			this.name = name;
		}

		public BigDecimal getPricePerNight() {
			return pricePerNight;
		}

		public void setPricePerNight(BigDecimal pricePerNight) {
			this.pricePerNight = pricePerNight;
		}

		public Integer getStarRating() {
			return starRating;
		}

		public void setStarRating(Integer starRating) {
			this.starRating = starRating;
		}

		public BigDecimal getUserRating() {
			return userRating;
		}

		public void setUserRating(BigDecimal userRating) {
			this.userRating = userRating;
		}

		public Boolean getSwimmingPool() {
			return swimmingPool;
		}

		public void setSwimmingPool(Boolean swimmingPool) {
			this.swimmingPool = swimmingPool;
		}

		public Boolean getWifi() {
			return wifi;
		}

		public void setWifi(Boolean wifi) {
			this.wifi = wifi;
		}

		public Boolean getBreakfast() {
			return breakfast;
		}

		public void setBreakfast(Boolean breakfast) {
			this.breakfast = breakfast;
		}

		public Integer getRoomCapacity() {
			return roomCapacity;
		}

		public void setRoomCapacity(Integer roomCapacity) {
			this.roomCapacity = roomCapacity;
		}

	}

	public static class CreateActivityReq {
		@NotNull(message = "Destination ID is required")
		private Long destinationId;
		@NotBlank(message = "Activity name is required")
		private String name;
		private String category = "Sightseeing";
		@NotNull(message = "Price is required")
		@DecimalMin(value = "0.00", message = "Price cannot be negative")
		private BigDecimal price;
		@Min(1)
		private Integer durationHours = 2;

		public Long getDestinationId() {
			return destinationId;
		}

		public void setDestinationId(Long destinationId) {
			this.destinationId = destinationId;
		}

		public String getName() {
			return name;
		}

		public void setName(String name) {
			this.name = name;
		}

		public String getCategory() {
			return category;
		}

		public void setCategory(String category) {
			this.category = category;
		}

		public BigDecimal getPrice() {
			return price;
		}

		public void setPrice(BigDecimal price) {
			this.price = price;
		}

		public Integer getDurationHours() {
			return durationHours;
		}

		public void setDurationHours(Integer durationHours) {
			this.durationHours = durationHours;
		}
	}

}
