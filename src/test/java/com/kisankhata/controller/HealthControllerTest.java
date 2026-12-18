package com.kisankhata.controller;
import com.kisankhata.config.DatabaseHealth;
import com.kisankhata.service.AuditLogService;
import com.kisankhata.service.AuthService;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(HealthController.class)
class HealthControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private DatabaseHealth databaseHealth;

	@MockitoBean
	private AuthService authService;

	@MockitoBean
	private AuditLogService auditLogService;

	@Test
	void reportsUpWhenDatabaseIsReachable() throws Exception {
		when(databaseHealth.isReachable()).thenReturn(true);

		mockMvc.perform(get("/api/health"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("UP"))
				.andExpect(jsonPath("$.database").value("UP"));
	}

	@Test
	void reportsDegradedWhenDatabaseIsDown() throws Exception {
		when(databaseHealth.isReachable()).thenReturn(false);

		mockMvc.perform(get("/api/health"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("DEGRADED"))
				.andExpect(jsonPath("$.database").value("DOWN"));
	}

}
