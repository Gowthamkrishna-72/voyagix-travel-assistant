package com.travelassistant.service;

import com.travelassistant.ai.AiClient;
import com.travelassistant.ai.Intent;
import com.travelassistant.ai.QueryValidator;
import com.travelassistant.dao.ActivityDao;
import com.travelassistant.dao.DestinationDao;
import com.travelassistant.dao.FlightDao;
import com.travelassistant.dao.HotelDao;
import com.travelassistant.dao.PaymentDao;
import com.travelassistant.dto.Dtos.AiQueryRes;
import com.travelassistant.model.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AiService {
	private final AiClient ai;
	private final QueryValidator validator;
	private final DestinationDao destinations;
	private final HotelDao hotels;
	private final PaymentDao payments;
	private final BookingService bookingService;
	private final FlightBookingService flightBookingService;
	private final ActivityBookingService activityBookingService;
	private final FlightDao flights;
	private final ActivityDao activities;

	public AiService(AiClient ai, QueryValidator validator, DestinationDao d, HotelDao h, PaymentDao p,
			BookingService bs, FlightBookingService fbs, ActivityBookingService abs,
			FlightDao flights, ActivityDao activities) {
		this.ai = ai;
		this.validator = validator;
		this.destinations = d;
		this.hotels = h;
		this.payments = p;
		this.bookingService = bs;
		this.flightBookingService = fbs;
		this.activityBookingService = abs;
		this.flights = flights;
		this.activities = activities;
	}

	public AiQueryRes handle(String message, User user) {
		AiQueryRes res = new AiQueryRes();
		Intent intent = ai.parseToIntent(message);

		if (intent == null) {
			res.setDenied(false);
			res.setReply("Hi there! I am Voyagix AI. How can I assist your trip planning today?");
			res.setData(List.of());
			return res;
		}

		QueryValidator.Decision decision = validator.check(intent, user);
		res.setIntent(intent.getIntent());

		if (!decision.isAllowed()) {
			res.setDenied(true);
			res.setReply(decision.getReason());
			return res;
		}

		switch (intent.getIntent()) {
		case "SEARCH_HOTELS" -> searchHotels(intent, res);
		case "RECOMMEND" -> recommend(intent, res);
		case "LIST_PAYMENTS" -> payments(user, res);
		case "SEARCH_FLIGHTS" -> searchFlights(intent, res);
		case "SEARCH_ACTIVITIES" -> searchActivities(intent, res);
		case "GREETING", "HELP", "GENERAL" -> handleGreetingOrHelp(intent, res);
		default -> {
			res.setReply("I'm here to help with all your travel queries! Try asking about hotels, flights, activities, or recommendations.");
			res.setData(List.of());
		}
		}
		return res;
	}

	private void searchHotels(Intent i, AiQueryRes res) {
		List<Map<String, Object>> results = hotels.findHotelsWithDestinationName(i.getMaxPrice(), i.getSwimmingPool());

		if (i.getDestination() != null && !i.getDestination().isBlank()) {
			String target = i.getDestination().trim().toLowerCase();
			results.removeIf(r -> {
				String dn = ((String) r.get("destinationName")).toLowerCase();
				String reg = r.get("region") != null ? ((String) r.get("region")).toLowerCase() : "";
				return !dn.equalsIgnoreCase(target) && !dn.contains(target) && !target.contains(dn) && !reg.contains(target);
			});
		}
		if (i.getMinimumStars() != null) {
			results.removeIf(r -> ((Number) r.get("starRating")).intValue() < i.getMinimumStars());
		}
		if (Boolean.TRUE.equals(i.getWifi())) {
			results.removeIf(r -> !Boolean.TRUE.equals(r.get("wifi")));
		}
		if (Boolean.TRUE.equals(i.getBreakfast())) {
			results.removeIf(r -> !Boolean.TRUE.equals(r.get("breakfast")));
		}

		if ("price".equalsIgnoreCase(i.getSortBy())) {
			results.sort(Comparator.comparing(r -> (BigDecimal) r.get("pricePerNight")));
		} else if ("rating".equalsIgnoreCase(i.getSortBy())) {
			results.sort((a, b) -> ((BigDecimal) b.get("userRating")).compareTo((BigDecimal) a.get("userRating")));
		}

		String locInfo = i.getDestination() != null ? " in " + i.getDestination() : "";

		// If exact combined criteria has no results, provide relaxed alternatives
		if (results.isEmpty()) {
			List<Map<String, Object>> relaxed = hotels.findHotelsWithDestinationName(null, i.getSwimmingPool());
			if (i.getDestination() != null && !i.getDestination().isBlank()) {
				String target = i.getDestination().trim().toLowerCase();
				relaxed.removeIf(r -> {
					String dn = ((String) r.get("destinationName")).toLowerCase();
					String reg = r.get("region") != null ? ((String) r.get("region")).toLowerCase() : "";
					return !dn.equalsIgnoreCase(target) && !dn.contains(target) && !target.contains(dn) && !reg.contains(target);
				});
			}
			if (i.getMinimumStars() != null) {
				relaxed.removeIf(r -> ((Number) r.get("starRating")).intValue() < i.getMinimumStars());
			}
			if (!relaxed.isEmpty()) {
				res.setData(relaxed);
				res.setReply("No exact matches under your budget, but here are " + relaxed.size() + " top rated " + (i.getMinimumStars() != null ? i.getMinimumStars() + "-star " : "") + "options" + locInfo + ":");
				return;
			}

			// Try relaxing star rating
			List<Map<String, Object>> budgetRelaxed = hotels.findHotelsWithDestinationName(i.getMaxPrice(), i.getSwimmingPool());
			if (i.getDestination() != null && !i.getDestination().isBlank()) {
				String target = i.getDestination().trim().toLowerCase();
				budgetRelaxed.removeIf(r -> {
					String dn = ((String) r.get("destinationName")).toLowerCase();
					String reg = r.get("region") != null ? ((String) r.get("region")).toLowerCase() : "";
					return !dn.equalsIgnoreCase(target) && !dn.contains(target) && !target.contains(dn) && !reg.contains(target);
				});
			}
			if (!budgetRelaxed.isEmpty()) {
				res.setData(budgetRelaxed);
				res.setReply("No 4+ star hotels matched under that budget, but here are " + budgetRelaxed.size() + " comfortable stays" + locInfo + ":");
				return;
			}

			res.setData(results);
			res.setReply("No hotels found matching your specific criteria" + locInfo + ". Try widening your budget or amenities!");
			return;
		}

		res.setData(results);
		String topHotel = (String) results.get(0).get("hotelName");
		BigDecimal topPrice = (BigDecimal) results.get(0).get("pricePerNight");
		res.setReply("Found " + results.size() + " hotel(s)" + locInfo + ". Top result: " + topHotel + " (₹" + topPrice + "/night).");
	}

	private void recommend(Intent i, AiQueryRes res) {
		List<Destination> all = destinations.findAll();
		List<Map<String, Object>> proposals = new ArrayList<>();

		for (Destination d : all) {
			if (i.getInterests() != null && i.getInterests().contains("beach")
					&& !Boolean.TRUE.equals(d.getHasBeaches())) {
				continue;
			}

			List<Hotel> hs = hotels.search(d.getDestinationId(), i.getBudget(), i.getMinimumStars(),
					i.getSwimmingPool(), i.getWifi(), i.getBreakfast());

			if (hs.isEmpty())
				continue;

			BigDecimal cheapest = hs.stream().map(Hotel::getPricePerNight).min(BigDecimal::compareTo)
					.orElse(BigDecimal.ZERO);
			BigDecimal estimated = cheapest.multiply(BigDecimal.valueOf(i.getDays() != null ? i.getDays() : 3));

			Map<String, Object> proposal = new LinkedHashMap<>();
			proposal.put("destination", d.getName());
			proposal.put("estimatedCost", estimated);
			proposal.put("why", whyReasons(d, i));
			proposals.add(proposal);
		}

		proposals.sort(Comparator.comparing(p -> ((BigDecimal) p.get("estimatedCost"))));
		res.setData(proposals);
		res.setReply(proposals.isEmpty() ? "I couldn't find destinations matching your criteria. Try adjusting your budget or interests."
				: "Top recommendation: " + proposals.get(0).get("destination") + " (Estimated cost: ₹" + proposals.get(0).get("estimatedCost") + ")");
	}

	private List<String> whyReasons(Destination d, Intent i) {
		List<String> why = new ArrayList<>();
		if (i.getInterests() != null) {
			if (i.getInterests().contains("beach") && Boolean.TRUE.equals(d.getHasBeaches())) {
				why.add("Pristine beaches & coastal charm");
			}
			if (i.getInterests().contains("adventure")) {
				why.add("Thrilling adventure sports");
			}
			if (i.getInterests().contains("culture")) {
				why.add("Historic culture & monuments");
			}
			if (i.getInterests().contains("nature")) {
				why.add("Scenic mountains & lush greenery");
			}
		}
		why.add("Fits your travel budget");
		why.add("Highly rated accommodations");
		return why;
	}

	private void payments(User user, AiQueryRes res) {
		List<Payment> all = payments.findAll();
		List<Payment> visible;

		boolean isAdmin = "ADMIN".equals(user.getRole().name());
		if (isAdmin) {
			visible = all;
		} else {
			List<Long> comboIds = bookingService.userBookings(user.getUserId()).stream().map(Booking::getBookingId)
					.collect(Collectors.toList());
			List<Long> flightIds = flightBookingService.mine(user.getUserId()).stream()
					.map(FlightBooking::getFlightBookingId).collect(Collectors.toList());
			List<Long> activityIds = activityBookingService.mine(user.getUserId()).stream()
					.map(ActivityBooking::getActivityBookingId).collect(Collectors.toList());

			visible = all.stream()
					.filter(p -> (p.getBookingId() != null && comboIds.contains(p.getBookingId()))
							|| (p.getFlightBookingId() != null && flightIds.contains(p.getFlightBookingId()))
							|| (p.getActivityBookingId() != null && activityIds.contains(p.getActivityBookingId())))
					.collect(Collectors.toList());
		}
		res.setData(visible);
		res.setReply("Here are " + visible.size() + " payment record(s)"
				+ (isAdmin ? " (platform-wide administrative view)." : " from your bookings."));
	}

	private void searchFlights(Intent i, AiQueryRes res) {
		List<Map<String, Object>> list = flights.searchFlights(i.getDestination(), i.getDepartureCity(), i.getMaxPrice());
		res.setData(list);
		if (list.isEmpty()) {
			res.setReply("No flights found matching your route or criteria.");
		} else {
			Map<String, Object> top = list.get(0);
			res.setReply("Found " + list.size() + " flight(s). Best fare: " + top.get("airline") + " ("
					+ top.get("departure_city") + " -> " + top.get("destination_name") + ") at ₹" + top.get("price"));
		}
	}

	private void searchActivities(Intent i, AiQueryRes res) {
		List<Map<String, Object>> list = activities.searchActivities(i.getDestination(), i.getCategory(), i.getMaxPrice());
		res.setData(list);
		if (list.isEmpty()) {
			res.setReply("No activities found for this destination or budget.");
		} else {
			Map<String, Object> top = list.get(0);
			res.setReply("Found " + list.size() + " activity/activities. Featured: " + top.get("name") + " in " + top.get("destination_name") + " (₹" + top.get("price") + ")");
		}
	}

	private void handleGreetingOrHelp(Intent i, AiQueryRes res) {
		if (i.getReply() != null && !i.getReply().isBlank()) {
			res.setReply(i.getReply());
		} else {
			res.setReply("Hi there! I am Voyagix AI. How can I assist your trip planning today?\n"
					+ "• Search hotels (e.g. '4-star hotels in Goa under ₹5000 with a pool')\n"
					+ "• Recommend destinations (e.g. 'Recommend a beach destination for 5 days')\n"
					+ "• Find flights (e.g. 'Flights to Goa' or 'Flights from Delhi')\n"
					+ "• Explore activities (e.g. 'Activities in Manali')\n"
					+ "• Check your booking payments (e.g. 'Show my payments')");
		}
		res.setData(List.of());
	}
}
