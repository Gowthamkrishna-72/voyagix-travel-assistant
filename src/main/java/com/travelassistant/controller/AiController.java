package com.travelassistant.controller;

import com.travelassistant.dao.UserDao;
import com.travelassistant.dto.Dtos.AiQueryReq;
import com.travelassistant.dto.Dtos.AiQueryRes;
import com.travelassistant.model.User;
import com.travelassistant.service.AiService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/ai")
public class AiController {
	private final AiService ai;
	private final UserDao users;

	public AiController(AiService ai, UserDao users) {
		this.ai = ai;
		this.users = users;
	}

	@PostMapping("/query")
	public AiQueryRes query(Authentication auth, @Valid @RequestBody AiQueryReq req) {
		User u = users.findByUsername(auth.getName()).orElseThrow();
		return ai.handle(req.getMessage(), u);
	}
}