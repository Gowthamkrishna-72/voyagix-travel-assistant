package com.travelassistant.controller;

import com.fasterxml.jackson.dataformat.xml.annotation.*;
import com.travelassistant.dao.*;
import com.travelassistant.dto.Dtos.CreateBookingReq;
import com.travelassistant.model.*;
import com.travelassistant.service.BookingService;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/xml")
public class XmlController {

	private final BookingService bookingService;
	private final UserDao users;
	private final DestinationDao destinations;
	private final HotelDao hotels;
	private final ActivityDao activities;
	private final FlightDao flights;
	private final JdbcTemplate jdbc;

	public XmlController(BookingService b, UserDao u, DestinationDao d, HotelDao h, ActivityDao a, FlightDao f,
			JdbcTemplate j) {
		this.bookingService = b;
		this.users = u;
		this.destinations = d;
		this.hotels = h;
		this.activities = a;
		this.flights = f;
		this.jdbc = j;
	}

	// ==========================================
	// XML STRUCTURES
	// ==========================================
	@JacksonXmlRootElement(localName = "Itinerary")
	public static class ItineraryXml {
		@JacksonXmlProperty(localName = "Meta")
		public MetaXml meta = new MetaXml();
		@JacksonXmlProperty(localName = "DestinationName")
		public String destinationName;
		@JacksonXmlProperty(localName = "Dates")
		public DatesXml dates = new DatesXml();

		@JacksonXmlElementWrapper(useWrapping = false)
	    @JacksonXmlProperty(localName = "FlightDetails")
		public List<FlightXml> flights = new ArrayList<>();

		@JacksonXmlProperty(localName = "Accommodation")
		public HotelXml hotel;

		// ★ CHANGED: Wrapper is "ActivityDetails", inner items are "Activity"
		@JacksonXmlElementWrapper(localName = "ActivityDetails")
		@JacksonXmlProperty(localName = "Activity")
		public List<ActivityXml> activities = new ArrayList<>();

		@JacksonXmlProperty(localName = "Billing")
		public BillingXml billing = new BillingXml();
	}

	public static class MetaXml {
		@JacksonXmlProperty(localName = "BookingReference")
		public String reference;
		@JacksonXmlProperty(localName = "Status")
		public String status;
		@JacksonXmlProperty(localName = "IssuedTo")
		public String issuedTo;
		@JacksonXmlProperty(localName = "GeneratedAt")
		public String generatedAt;
	}

	public static class DatesXml {
		@JacksonXmlProperty(localName = "CheckIn")
		public String checkIn;
		@JacksonXmlProperty(localName = "CheckOut")
		public String checkOut;
		@JacksonXmlProperty(localName = "TotalNights")
		public long nights;
	}

	public static class FlightXml {
		@JacksonXmlProperty(localName = "Airline")
		public String airline;
		@JacksonXmlProperty(localName = "DepartureCity")
		public String city;
		@JacksonXmlProperty(localName = "DepartureDate")
		public String date;
		@JacksonXmlProperty(localName = "Passengers")
		public int passengers;
		@JacksonXmlProperty(localName = "Price")
		public BigDecimal price;
	}

	public static class HotelXml {
		@JacksonXmlProperty(localName = "HotelName")
		public String name;
		@JacksonXmlProperty(localName = "StarRating")
		public int stars;
		@JacksonXmlProperty(localName = "PricePerNight")
		public BigDecimal pricePerNight;
		@JacksonXmlProperty(localName = "RoomCapacity")
		public Integer roomCapacity;
		@JacksonXmlProperty(localName = "RoomsBooked")
		public Integer roomsBooked;
		@JacksonXmlProperty(localName = "Guests")
		public Integer guests;
	}

	public static class ActivityXml {
		@JacksonXmlProperty(localName = "Name")
		public String name;
		@JacksonXmlProperty(localName = "Date")
		public String date;
		@JacksonXmlProperty(localName = "Quantity")
		public int quantity;
		@JacksonXmlProperty(localName = "Price")
		public BigDecimal price;
	}

	public static class BillingXml {
		@JacksonXmlProperty(localName = "HotelTotal")
		public BigDecimal hotelTotal;
		@JacksonXmlProperty(localName = "FlightTotal")
		public BigDecimal flightTotal;
		@JacksonXmlProperty(localName = "ActivitiesTotal")
		public BigDecimal activitiesTotal;
		@JacksonXmlProperty(localName = "GrandTotal")
		public BigDecimal grandTotal;
		@JacksonXmlProperty(localName = "PaymentStatus")
		public String status;
	}

	// ==========================================
	// EXPORT ITINERARY
	// ==========================================
	@GetMapping(value = "/export", produces = MediaType.APPLICATION_XML_VALUE)
	public ItineraryXml export(@RequestParam(required = false) Long bookingId, Authentication auth) {
		User u = users.findByUsername(auth.getName()).orElseThrow();
		List<Booking> bookings = bookingService.userBookings(u.getUserId());

		ItineraryXml xml = new ItineraryXml();
		if (bookings.isEmpty())
			return xml;

		Booking b;
		if (bookingId != null) {
		    b = bookings.stream()
		        .filter(x -> x.getBookingId().equals(bookingId))
		        .findFirst()
		        .orElseThrow(() -> new RuntimeException("Booking not found or access denied"));
		} else {
		    // Fallback to the most recent booking
		    b = bookings.stream()
		        .max((a, c) -> a.getBookingId().compareTo(c.getBookingId()))
		        .orElseThrow(() -> new RuntimeException("No bookings found"));
		}

		// 1. Meta
		xml.meta.reference = "TRV-" + (10000 + b.getBookingId());
		xml.meta.status = b.getStatus();
		xml.meta.issuedTo = u.getUsername();
		xml.meta.generatedAt = LocalDateTime.now().toString();

		// 2. Destination & Dates
		destinations.findById(b.getDestinationId()).ifPresent(d -> xml.destinationName = d.getName());
		xml.dates.checkIn = b.getCheckIn().toString();
		xml.dates.checkOut = b.getCheckOut().toString();
		xml.dates.nights = ChronoUnit.DAYS.between(b.getCheckIn(), b.getCheckOut());

		// 3. Flights
		BigDecimal flightTotal = BigDecimal.ZERO;
		for (FlightBooking fb : b.getFlights()) {
			flights.findById(fb.getFlightId()).ifPresent(f -> {
				FlightXml fx = new FlightXml();
				fx.airline = f.getAirline();
				fx.city = f.getDepartureCity();
				fx.date = fb.getDepartureDate().toString();
				fx.passengers = fb.getPassengers();
				fx.price = fb.getTotalAmount();
				xml.flights.add(fx);
			});
			flightTotal = flightTotal.add(fb.getTotalAmount());
		}

		// 4. Hotel
		hotels.findById(b.getHotelId()).ifPresent(h -> {
			xml.hotel = new HotelXml();
			xml.hotel.name = h.getName();
			xml.hotel.stars = h.getStarRating();
			xml.hotel.pricePerNight = h.getPricePerNight();
			xml.hotel.roomCapacity = h.getRoomCapacity();
			xml.hotel.roomsBooked = b.getRooms();
			xml.hotel.guests = b.getGuests();
		});

		// 5. Activities
		BigDecimal activitiesTotal = BigDecimal.ZERO;
		for (ActivityBooking ab : b.getActivities()) {
			activities.findById(ab.getActivityId()).ifPresent(a -> {
				ActivityXml ax = new ActivityXml();
				ax.name = a.getName();
				ax.date = ab.getActivityDate().toString();
				ax.quantity = ab.getQuantity();
				ax.price = ab.getTotalAmount();
				xml.activities.add(ax);
			});
			activitiesTotal = activitiesTotal.add(ab.getTotalAmount());
		}

		// 6. Billing
		xml.billing.hotelTotal = b.getHotelSubtotal();
		xml.billing.flightTotal = flightTotal;
		xml.billing.activitiesTotal = activitiesTotal;
		xml.billing.grandTotal = b.getTotalAmount();
		xml.billing.status = "PAID";

		return xml;
	}

	// ==========================================
	// IMPORT ITINERARY
	// ==========================================
	@PostMapping(value = "/import", consumes = MediaType.APPLICATION_XML_VALUE)
	public Booking importXml(Authentication auth, @RequestBody ItineraryXml xml) {
		if (xml == null || xml.destinationName == null || xml.destinationName.isBlank()) {
			throw new IllegalArgumentException("XML must include <DestinationName>");
		}
		if (xml.hotel == null || xml.hotel.name == null || xml.hotel.name.isBlank()) {
			throw new IllegalArgumentException("XML must include <Accommodation><HotelName>");
		}
		if (xml.dates == null || xml.dates.checkIn == null || xml.dates.checkOut == null) {
			throw new IllegalArgumentException("XML must include <Dates><CheckIn> and <CheckOut>");
		}
		User u = users.findByUsername(auth.getName()).orElseThrow();

		// 1. Destination ID
		List<Destination> destMatches = destinations.findByNameContainingIgnoreCase(xml.destinationName.trim());
		if (destMatches.isEmpty())
			throw new IllegalArgumentException("Destination not found: " + xml.destinationName);
		Long destinationId = destMatches.get(0).getDestinationId();

		// 2. Hotel ID
		List<Hotel> hotelMatches = hotels.findByNameContainingIgnoreCase(xml.hotel.name.trim());
		if (hotelMatches.isEmpty())
			throw new IllegalArgumentException("Hotel not found: " + xml.hotel.name);
		Long hotelId = hotelMatches.get(0).getHotelId();

		// 3. Flight ID (Optional)
		Long flightId = null;
		if (xml.flights != null && !xml.flights.isEmpty()) {
			FlightXml fx = xml.flights.get(0);
			List<Map<String, Object>> flightRows = jdbc.queryForList(
					"SELECT flight_id FROM flights WHERE airline = ? AND destination_id = ? AND departure_city = ?",
					fx.airline, destinationId, fx.city);
			if (!flightRows.isEmpty()) {
				flightId = ((Number) flightRows.get(0).get("flight_id")).longValue();
			}
		}

		// 4. Activity IDs (Optional)
		List<Long> activityIds = new ArrayList<>();
		List<LocalDate> activityDates = new ArrayList<>();
		List<Integer> activityQuantities = new ArrayList<>();

		if (xml.activities != null && !xml.activities.isEmpty()) {
			for (ActivityXml ax : xml.activities) {
				List<Map<String, Object>> rows = jdbc.queryForList(
						"SELECT activity_id FROM activities WHERE name = ? AND destination_id = ?", ax.name,
						destinationId);
				if (!rows.isEmpty()) {
					activityIds.add(((Number) rows.get(0).get("activity_id")).longValue());
					activityDates.add(LocalDate.parse(ax.date));
					activityQuantities.add(ax.quantity > 0 ? ax.quantity : 1);
				}
			}
		}

		// 5. Create Booking
		CreateBookingReq req = new CreateBookingReq();
		req.setDestinationId(destinationId);
		req.setHotelId(hotelId);
		req.setFlightId(flightId);
		req.setFlightPassengers(
				flightId != null && xml.flights != null && !xml.flights.isEmpty() ? xml.flights.get(0).passengers
						: null);
		req.setCheckIn(LocalDate.parse(xml.dates.checkIn));
		req.setCheckOut(LocalDate.parse(xml.dates.checkOut));
		req.setActivityIds(activityIds);
		req.setActivityDates(activityDates);
		req.setActivityQuantities(activityQuantities);

		// Fallback for guests/rooms
		if (xml.hotel.guests != null) {
			req.setGuests(xml.hotel.guests);
		} else if (xml.hotel.roomsBooked != null) {
			Hotel h = hotels.findById(hotelId).orElse(null);
			int capacity = (h != null && h.getRoomCapacity() != null) ? h.getRoomCapacity() : 2;
			req.setGuests(capacity * xml.hotel.roomsBooked);
		} else {
			req.setGuests(1);
		}

		return bookingService.create(u.getUserId(), req);
	}
}