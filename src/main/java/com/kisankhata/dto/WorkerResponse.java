package com.kisankhata.dto;
import com.kisankhata.entity.Worker;
import java.math.BigDecimal;
import java.time.LocalDate;


public record WorkerResponse(
		Long id,
		String fullName,
		String phone,
		boolean active,
		String village,
		LocalDate joiningDate,
		String defaultPayType,
		BigDecimal defaultRate,
		BigDecimal advanceLimit) {

	public static WorkerResponse from(Worker worker) {
		return new WorkerResponse(
				worker.getId(), worker.getFullName(), worker.getPhone(), worker.isActive(),
				worker.getVillage(), worker.getJoiningDate(), worker.getDefaultPayType().name(),
				worker.getDefaultRate(), worker.getAdvanceLimit());
	}
}
