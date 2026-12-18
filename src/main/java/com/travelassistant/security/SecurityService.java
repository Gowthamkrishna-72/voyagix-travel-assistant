package com.travelassistant.security;

import com.travelassistant.model.User;
import org.springframework.stereotype.Component;
import java.util.Map;
import java.util.Set;


@Component
public class SecurityService {
	public enum Classification {
		PUBLIC, CONFIDENTIAL, SECRET, TOP_SECRET
	}

	private static final Map<User.Clearance, Integer> CLEARANCE_LEVEL = Map.of(User.Clearance.PUBLIC, 0,
			User.Clearance.CONFIDENTIAL, 1, // Customers
			User.Clearance.SECRET, 2, // Travel Agents
			User.Clearance.TOP_SECRET, 3 // Admins
	);

	private static final Map<Classification, Integer> CLASS_LEVEL = Map.of(Classification.PUBLIC, 0,
			Classification.CONFIDENTIAL, 1, Classification.SECRET, 2, // Flight/Hotel inventory data
			Classification.TOP_SECRET, 3 // Payments / Revenue / User Data
	);
	private static final Map<User.Role, Set<String>> DAC = Map.of(User.Role.CUSTOMER,
			Set.of("VIEW_DESTINATIONS", "VIEW_HOTELS", "CREATE_BOOKING", "VIEW_OWN_BOOKING"), User.Role.TRAVEL_AGENT,
			Set.of("VIEW_DESTINATIONS", "VIEW_HOTELS", "CREATE_BOOKING", "VIEW_OWN_BOOKING", "MODIFY_HOTEL",
					"VIEW_ALL_BOOKINGS", "CREATE_ACTIVITY", "DELETE_ACTIVITY" // ★ NEW for Agent
			), User.Role.ADMIN,
			Set.of("VIEW_DESTINATIONS", "VIEW_HOTELS", "CREATE_BOOKING", "VIEW_OWN_BOOKING", "MODIFY_HOTEL",
					"VIEW_ALL_BOOKINGS", "MANAGE_USERS", "VIEW_PAYMENTS", "CREATE_ACTIVITY", "DELETE_ACTIVITY", // ★ NEW
																												// for
																												// Admin
					"CREATE_FLIGHT", "DELETE_FLIGHT", "VIEW_FLIGHT_STATS" // ★ NEW for Admin
			));

	public boolean dacAllowed(User.Role role, String permission) {
		return DAC.getOrDefault(role, Set.of()).contains(permission);
	}

	public boolean macAllowed(User.Clearance clearance, Classification dataClass) {
		return CLEARANCE_LEVEL.getOrDefault(clearance, 0) >= CLASS_LEVEL.getOrDefault(dataClass, 0);
	}
}
