package com.travelassistant.security;

import com.travelassistant.ai.Intent;
import com.travelassistant.ai.QueryValidator;
import com.travelassistant.model.User;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SecurityServiceAndValidatorTest {

	private final SecurityService security = new SecurityService();
	private final QueryValidator validator = new QueryValidator(security);

	@Test
	void rbacAndMacPoliciesEnforced() {
		assertTrue(security.dacAllowed(User.Role.CUSTOMER, "CREATE_BOOKING"));
		assertFalse(security.dacAllowed(User.Role.CUSTOMER, "MANAGE_USERS"));
		assertTrue(security.dacAllowed(User.Role.TRAVEL_AGENT, "MODIFY_HOTEL"));
		assertFalse(security.dacAllowed(User.Role.TRAVEL_AGENT, "CREATE_FLIGHT"));
		assertTrue(security.dacAllowed(User.Role.ADMIN, "CREATE_FLIGHT"));

		assertFalse(security.macAllowed(User.Clearance.CONFIDENTIAL, SecurityService.Classification.TOP_SECRET));
		assertTrue(security.macAllowed(User.Clearance.TOP_SECRET, SecurityService.Classification.TOP_SECRET));
	}

	@Test
	void validatorRejectsUnknownIntentAndAllowsValidOnes() {
		User customer = new User();
		customer.setRole(User.Role.CUSTOMER);
		customer.setClearance(User.Clearance.CONFIDENTIAL);

		Intent invalid = new Intent();
		invalid.setIntent("DROP_TABLE");
		assertFalse(validator.check(invalid, customer).isAllowed());

		Intent valid = new Intent();
		valid.setIntent("SEARCH_HOTELS");
		assertTrue(validator.check(valid, customer).isAllowed());
	}
}
