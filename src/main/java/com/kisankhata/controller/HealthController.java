package com.kisankhata.controller;
import com.kisankhata.config.DatabaseHealth;
import com.kisankhata.dto.HealthResponse;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/health")
public class HealthController {

	private final DatabaseHealth databaseHealth;

	public HealthController(DatabaseHealth databaseHealth) {
		this.databaseHealth = databaseHealth;
	}

	@GetMapping
	public HealthResponse health() {
		boolean databaseUp = databaseHealth.isReachable();
		String database = databaseUp ? "UP" : "DOWN";
		String status = databaseUp ? "UP" : "DEGRADED";
		return new HealthResponse(status, database);
	}

}
