package com.kisankhata.config;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class DatabaseHealth {

	private final JdbcTemplate jdbcTemplate;

	public DatabaseHealth(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	public boolean isReachable() {
		try {
			Integer result = jdbcTemplate.queryForObject("SELECT 1", Integer.class);
			return result != null && result == 1;
		} catch (DataAccessException exception) {
			return false;
		}
	}

}
