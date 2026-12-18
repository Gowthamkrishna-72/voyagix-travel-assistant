package com.travelassistant.ai;

import com.travelassistant.model.User;
import com.travelassistant.security.SecurityService;
import org.springframework.stereotype.Component;
import java.util.Set;

@Component
public class QueryValidator {
	private final SecurityService security;
	private static final Set<String> ALLOWED_INTENTS = Set.of(
		"SEARCH_HOTELS", "RECOMMEND", "LIST_PAYMENTS",
		"SEARCH_FLIGHTS", "SEARCH_ACTIVITIES", "GREETING", "HELP", "GENERAL"
	);

	public QueryValidator(SecurityService security) {
		this.security = security;
	}

	public Decision check(Intent intent, User user) {
		if (intent == null || intent.getIntent() == null || !ALLOWED_INTENTS.contains(intent.getIntent())) {
			return Decision.deny("Unsupported or unrecognized travel query.");
		}

		if ("LIST_PAYMENTS".equals(intent.getIntent())) {
			boolean canViewAll = security.dacAllowed(user.getRole(), "VIEW_PAYMENTS")
					&& security.macAllowed(user.getClearance(), SecurityService.Classification.TOP_SECRET);
			boolean canViewOwn = security.dacAllowed(user.getRole(), "VIEW_OWN_BOOKING");
			if (!canViewAll && !canViewOwn) {
				return Decision.deny("Your role or clearance does not permit viewing payment records.");
			}
		}

		if ("SEARCH_HOTELS".equals(intent.getIntent()) || "RECOMMEND".equals(intent.getIntent())) {
			if (!security.dacAllowed(user.getRole(), "VIEW_HOTELS")) {
				return Decision.deny("You do not have permission to view hotels.");
			}
		}

		return Decision.allow();
	}

	public static class Decision {
		private final boolean allowed;
		private final String reason;

		private Decision(boolean allowed, String reason) {
			this.allowed = allowed;
			this.reason = reason;
		}

		public static Decision allow() {
			return new Decision(true, null);
		}

		public static Decision deny(String r) {
			return new Decision(false, r);
		}

		public boolean isAllowed() {
			return allowed;
		}

		public String getReason() {
			return reason;
		}
	}
}
