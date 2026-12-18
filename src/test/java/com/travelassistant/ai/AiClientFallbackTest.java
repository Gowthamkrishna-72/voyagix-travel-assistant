package com.travelassistant.ai;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class AiClientFallbackTest {

	private final AiClient client = new AiClient();

	@Test
	void parsesHotelSearchWithPriceAndAmenities() {
		Intent intent = client.parseFallback("Find 4-star hotels in Goa under 5000 with a pool and wifi");
		assertEquals("SEARCH_HOTELS", intent.getIntent());
		assertEquals("Goa", intent.getDestination());
		assertEquals(4, intent.getMinimumStars());
		assertEquals(new BigDecimal("5000"), intent.getMaxPrice());
		assertTrue(Boolean.TRUE.equals(intent.getSwimmingPool()));
		assertTrue(Boolean.TRUE.equals(intent.getWifi()));
	}

	@Test
	void parsesFlightRouteAndRecommendations() {
		Intent flight = client.parseFallback("Flights from Delhi to Manali under 8000");
		assertEquals("SEARCH_FLIGHTS", flight.getIntent());
		assertEquals("delhi", flight.getDepartureCity());
		assertEquals("Manali", flight.getDestination());

		Intent rec = client.parseFallback("Recommend a beach vacation for 5 days");
		assertEquals("RECOMMEND", rec.getIntent());
		assertEquals(5, rec.getDays());
		assertTrue(rec.getInterests().contains("beach"));
	}

	@Test
	void parsesPaymentsAndGreetings() {
		assertEquals("LIST_PAYMENTS", client.parseFallback("Show my payments").getIntent());
		assertEquals("GREETING", client.parseFallback("Hello there").getIntent());
		assertEquals("HELP", client.parseFallback("help").getIntent());
	}
}
