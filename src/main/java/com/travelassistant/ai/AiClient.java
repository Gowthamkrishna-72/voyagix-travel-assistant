package com.travelassistant.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class AiClient {
	private static final Logger log = LoggerFactory.getLogger(AiClient.class);

	@Value("${app.ai.gemini.api-key:}")
	private String apiKey;

	@Value("${app.ai.gemini.url}")
	private String primaryUrl;

	private final RestTemplate rest;
	private final ObjectMapper mapper = new ObjectMapper();

	public AiClient() {
		SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
		factory.setConnectTimeout(5000);
		factory.setReadTimeout(10000);
		this.rest = new RestTemplate(factory);
	}

	private static final String[] BACKUP_MODELS = {
		"https://generativelanguage.googleapis.com/v1beta/models/gemini-flash-lite-latest:generateContent",
		"https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent",
		"https://generativelanguage.googleapis.com/v1beta/models/gemini-3.8-flash:generateContent"
	};

	private static final List<String> KNOWN_DESTINATIONS = List.of(
		"Goa", "Manali", "Jaipur", "Kerala", "Udaipur", "Rishikesh", "Varanasi",
		"Darjeeling", "Andaman", "Shimla", "Agra", "Munnar", "Pondicherry",
		"Leh Ladakh", "Mumbai", "Ooty", "Amritsar", "Kolkata", "Coorg", "Jodhpur",
		"Khajuraho", "Gokarna", "Hampi", "Pushkar", "Alleppey", "Delhi", "Bangalore"
	);

	public Intent parseToIntent(String userMessage) {
		if (userMessage == null || userMessage.isBlank()) {
			Intent fallback = new Intent();
			fallback.setIntent("GREETING");
			fallback.setReply("Hello! How can I help you plan your journey today?");
			return fallback;
		}

		// Try calling Gemini first if apiKey is available
		if (apiKey != null && !apiKey.isBlank()) {
			List<String> urlsToTry = new ArrayList<>();
			if (primaryUrl != null && !primaryUrl.isBlank()) {
				urlsToTry.add(primaryUrl);
			}
			for (String backup : BACKUP_MODELS) {
				if (!urlsToTry.contains(backup)) {
					urlsToTry.add(backup);
				}
			}

			for (String endpointUrl : urlsToTry) {
				try {
					Intent parsed = executeGeminiRequest(userMessage, endpointUrl);
					if (parsed != null && parsed.getIntent() != null) {
						return parsed;
					}
				} catch (Exception e) {
					log.warn("Gemini attempt failed for {}: {}", endpointUrl, e.getMessage());
				}
			}
		}

		// Seamless high-accuracy heuristic NLP fallback when Gemini is offline / overloaded
		log.debug("Using heuristic NLP fallback for travel query");
		return parseFallback(userMessage);
	}

	private Intent executeGeminiRequest(String userMessage, String endpointUrl) throws Exception {
		String prompt = """
				You are Voyagix AI, a smart travel assistant for a DBMS Travel & Booking application.
				Convert the user's travel request into STRICT JSON with these keys:
				intent (one of: SEARCH_HOTELS, RECOMMEND, LIST_PAYMENTS, SEARCH_FLIGHTS, SEARCH_ACTIVITIES, GREETING, HELP),
				destination (e.g. Goa, Manali, Kerala, etc., or null),
				maxPrice (numeric or null),
				minimumStars (numeric 1-5 or null),
				swimmingPool (true/false/null),
				wifi (true/false/null),
				breakfast (true/false/null),
				sortBy (price | rating | null),
				interests (array of strings such as ["beach", "adventure", "heritage"]),
				days (numeric or null),
				budget (numeric or null),
				departureCity (e.g. Mumbai, Delhi, or null),
				reply (brief friendly text response or null).
				Reply with JSON ONLY. User message: "%s"
				""".formatted(userMessage.replace("\"", "\\\""));

		Map<String, Object> body = Map.of("contents", List.of(Map.of("parts", List.of(Map.of("text", prompt)))));
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);
		headers.set("x-goog-api-key", apiKey);

		ResponseEntity<String> response = rest.exchange(endpointUrl, HttpMethod.POST, new HttpEntity<>(body, headers),
				String.class);

		if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
			return null;
		}

		JsonNode root = mapper.readTree(response.getBody());
		JsonNode candidates = root.path("candidates");
		if (!candidates.isArray() || candidates.isEmpty()) {
			return null;
		}

		String text = candidates.get(0).path("content").path("parts").get(0).path("text").asText();
		if (text == null || text.isBlank()) {
			return null;
		}

		// Extract JSON substring between the first '{' and the last '}'
		int start = text.indexOf('{');
		int end = text.lastIndexOf('}');
		if (start >= 0 && end > start) {
			text = text.substring(start, end + 1);
		}

		return mapper.readValue(text, Intent.class);
	}

	public Intent parseFallback(String message) {
		Intent intent = new Intent();
		String lower = message.toLowerCase().trim();

		// 1. Detect greetings & general queries
		if (lower.matches("^(hi|hello|hey|greetings|good (morning|afternoon|evening)|howdy)\\b.*")
				|| lower.contains("who are you") || lower.contains("what can you do") || lower.equals("help")) {
			intent.setIntent(lower.contains("help") || lower.contains("what can you do") ? "HELP" : "GREETING");
			intent.setReply("Hello! I am Voyagix AI, your intelligent travel assistant. I can help you search hotels, find flights, explore activities, recommend vacations, or view your payments.");
			return intent;
		}

		// 2. Detect payments
		if (lower.contains("payment") || lower.contains("spent") || lower.contains("transaction") || lower.contains("receipt")) {
			intent.setIntent("LIST_PAYMENTS");
			return intent;
		}

		// 3. Detect flights
		if (lower.contains("flight") || lower.contains("air") || lower.contains("plane") || lower.contains("fly") || lower.contains("airline")) {
			intent.setIntent("SEARCH_FLIGHTS");
		}
		// 4. Detect activities
		else if (lower.contains("activity") || lower.contains("activities") || lower.contains("things to do") || lower.contains("scuba")
				|| lower.contains("rafting") || lower.contains("trek") || lower.contains("sightseeing")) {
			intent.setIntent("SEARCH_ACTIVITIES");
		}
		// 5. Detect recommendations
		else if (lower.contains("recommend") || lower.contains("suggest") || lower.contains("where to go") || lower.contains("vacation")
				|| (lower.contains("days") && !lower.contains("hotel"))) {
			intent.setIntent("RECOMMEND");
		}
		// 6. Default travel intent: SEARCH_HOTELS
		else {
			intent.setIntent("SEARCH_HOTELS");
		}

		// Extract Destination
		for (String dest : KNOWN_DESTINATIONS) {
			if (lower.contains(dest.toLowerCase())) {
				intent.setDestination(dest);
				break;
			}
		}

		// Extract Departure City for flights (e.g. "from Delhi to Goa")
		Matcher mRoute = Pattern.compile("from\\s+([a-zA-Z\\s]+?)\\s+to\\s+([a-zA-Z\\s]+)").matcher(lower);
		if (mRoute.find()) {
			intent.setDepartureCity(mRoute.group(1).trim());
			if (intent.getDestination() == null) {
				intent.setDestination(mRoute.group(2).trim());
			}
		}

		// Extract Star Rating (e.g. "4-star", "5 star", "3 stars")
		Matcher mStars = Pattern.compile("(\\d+)\\s*-?\\s*stars?").matcher(lower);
		if (mStars.find()) {
			try {
				int stars = Integer.parseInt(mStars.group(1));
				if (stars >= 1 && stars <= 5) {
					intent.setMinimumStars(stars);
				}
			} catch (Exception ignored) {}
		}

		// Extract Max Price / Budget
		Matcher mPrice = Pattern.compile("(?:under|below|budget of|budget|less than|<|₹|rs\\.?|inr)\\s*(\\d+)").matcher(lower);
		if (mPrice.find()) {
			try {
				BigDecimal amt = new BigDecimal(mPrice.group(1));
				intent.setMaxPrice(amt);
				intent.setBudget(amt);
			} catch (Exception ignored) {}
		} else {
			Matcher mPriceSuffix = Pattern.compile("(\\d+)\\s*(?:rs|rupees|inr|bucks)").matcher(lower);
			if (mPriceSuffix.find()) {
				try {
					BigDecimal amt = new BigDecimal(mPriceSuffix.group(1));
					intent.setMaxPrice(amt);
					intent.setBudget(amt);
				} catch (Exception ignored) {}
			}
		}

		// Extract Days (e.g. "for 5 days", "3 day trip")
		Matcher mDays = Pattern.compile("(\\d+)\\s*days?").matcher(lower);
		if (mDays.find()) {
			try {
				intent.setDays(Integer.parseInt(mDays.group(1)));
			} catch (Exception ignored) {}
		}

		// Extract Amenities
		if (lower.contains("pool") || lower.contains("swimming")) {
			intent.setSwimmingPool(true);
		}
		if (lower.contains("wifi") || lower.contains("wi-fi") || lower.contains("internet")) {
			intent.setWifi(true);
		}
		if (lower.contains("breakfast") || lower.contains("food") || lower.contains("meal")) {
			intent.setBreakfast(true);
		}

		// Extract Sort By
		if (lower.contains("cheap") || lower.contains("lowest price") || lower.contains("economic") || lower.contains("affordable")) {
			intent.setSortBy("price");
		} else if (lower.contains("best") || lower.contains("top rated") || lower.contains("highest rated")) {
			intent.setSortBy("rating");
		}

		// Extract Interests
		List<String> interests = new ArrayList<>();
		if (lower.contains("beach") || lower.contains("sea") || lower.contains("coast")) {
			interests.add("beach");
		}
		if (lower.contains("adventure") || lower.contains("sports") || lower.contains("rafting") || lower.contains("trek")) {
			interests.add("adventure");
		}
		if (lower.contains("heritage") || lower.contains("history") || lower.contains("culture") || lower.contains("temple") || lower.contains("palace")) {
			interests.add("culture");
		}
		if (lower.contains("nature") || lower.contains("hill") || lower.contains("mountain") || lower.contains("forest")) {
			interests.add("nature");
		}
		if (!interests.isEmpty()) {
			intent.setInterests(interests);
		}

		return intent;
	}
}
