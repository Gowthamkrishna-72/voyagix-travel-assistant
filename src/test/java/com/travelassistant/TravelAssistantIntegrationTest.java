package com.travelassistant;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TravelAssistantIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private JdbcTemplate jdbc;

	private final ObjectMapper mapper = new ObjectMapper();
	private Long destId;
	private Long hotelId;

	@BeforeEach
	void seedTestCatalogIfEmpty() {
		Integer destCount = jdbc.queryForObject("SELECT COUNT(*) FROM destinations", Integer.class);
		if (destCount == null || destCount == 0) {
			jdbc.update(
					"INSERT INTO destinations(name, state, country, region, description, average_budget, best_season, has_beaches) VALUES (?,?,?,?,?,?,?,?)",
					"Goa", "Goa", "India", "West", "Sunny beaches", 15000, "Nov-Feb", true);
		}
		destId = jdbc.queryForObject("SELECT destination_id FROM destinations LIMIT 1", Long.class);

		Integer hotelCount = jdbc.queryForObject("SELECT COUNT(*) FROM hotels WHERE destination_id = ?", Integer.class, destId);
		if (hotelCount == null || hotelCount == 0) {
			jdbc.update(
					"INSERT INTO hotels(destination_id, name, price_per_night, star_rating, user_rating, swimming_pool, wifi, breakfast, room_capacity) VALUES (?,?,?,?,?,?,?,?,?)",
					destId, "Test Sea Resort", 4000, 4, 4.5, true, true, true, 2);
		}
		hotelId = jdbc.queryForObject("SELECT hotel_id FROM hotels WHERE destination_id = ? LIMIT 1", Long.class, destId);
	}

	@Test
	void healthAndPublicEndpointsWork() throws Exception {
		mockMvc.perform(get("/api/public/health"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("UP"))
				.andExpect(jsonPath("$.database").value("UP"));

		mockMvc.perform(get("/api/public/destinations"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));
	}

	@Test
	void unauthenticatedAccessToProtectedEndpointsIsRejected() throws Exception {
		mockMvc.perform(get("/api/bookings"))
				.andExpect(status().isForbidden());
		mockMvc.perform(get("/api/admin/stats"))
				.andExpect(status().isForbidden());
	}

	@Test
	void endToEndRegisterBookingCancelRefundAiAndXxeProtection() throws Exception {
		String username = "testuser_" + UUID.randomUUID().toString().substring(0, 8);
		String registerJson = """
				{
				  "username": "%s",
				  "password": "StrongPass123",
				  "fullName": "Test Traveler",
				  "email": "test@example.com",
				  "phone": "9876543210",
				  "address": "123 Test Ave"
				}
				""".formatted(username);

		// 1. Register
		MvcResult regRes = mockMvc.perform(post("/api/auth/register")
				.with(csrf())
				.contentType(MediaType.APPLICATION_JSON)
				.content(registerJson))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.username").value(username))
				.andExpect(jsonPath("$.role").value("CUSTOMER"))
				.andReturn();

		MockHttpSession session = (MockHttpSession) regRes.getRequest().getSession(false);
		assertNotNull(session);

		// 2. Profile decryption check
		mockMvc.perform(get("/api/auth/me").session(session))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.phone").value("9876543210"))
				.andExpect(jsonPath("$.address").value("123 Test Ave"));

		// 3. Role-based access denial for CUSTOMER on admin/agent endpoints
		mockMvc.perform(get("/api/admin/stats").session(session))
				.andExpect(status().isForbidden());
		mockMvc.perform(get("/api/agent/stats").session(session))
				.andExpect(status().isForbidden());

		// 4. Create booking
		LocalDate checkIn = LocalDate.now().plusDays(5);
		LocalDate checkOut = LocalDate.now().plusDays(7);
		String bookingJson = """
				{
				  "destinationId": %d,
				  "hotelId": %d,
				  "guests": 2,
				  "checkIn": "%s",
				  "checkOut": "%s"
				}
				""".formatted(destId, hotelId, checkIn, checkOut);

		MvcResult bookRes = mockMvc.perform(post("/api/bookings")
				.session(session)
				.with(csrf())
				.contentType(MediaType.APPLICATION_JSON)
				.content(bookingJson))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("CONFIRMED"))
				.andReturn();

		JsonNode bookNode = mapper.readTree(bookRes.getResponse().getContentAsString());
		long bookingId = bookNode.get("bookingId").asLong();

		// 5. Cancel booking -> triggers refund payment
		mockMvc.perform(patch("/api/bookings/" + bookingId + "/cancel")
				.session(session)
				.with(csrf()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.cancelled").value(true));

		// 6. Verify payments show both PAID and REFUNDED
		mockMvc.perform(get("/api/payments").session(session))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].status", hasItems("PAID", "REFUNDED")));

		// 7. AI Assistant query
		mockMvc.perform(post("/api/ai/query")
				.session(session)
				.with(csrf())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"message\": \"Find hotels in Goa\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.intent").value("SEARCH_HOTELS"))
				.andExpect(jsonPath("$.denied").value(false));

		// 8. XML export works
		mockMvc.perform(get("/api/xml/export?bookingId=" + bookingId).session(session))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("<Itinerary>")));

		// 9. XXE injection payload must be rejected
		String xxePayload = """
				<?xml version="1.0" encoding="UTF-8"?>
				<!DOCTYPE foo [ <!ENTITY xxe SYSTEM "file:///etc/passwd"> ]>
				<Itinerary><DestinationName>&xxe;</DestinationName></Itinerary>
				""";
		mockMvc.perform(post("/api/xml/import")
				.session(session)
				.with(csrf())
				.contentType(MediaType.APPLICATION_XML)
				.content(xxePayload))
				.andExpect(status().isBadRequest());
	}
}
