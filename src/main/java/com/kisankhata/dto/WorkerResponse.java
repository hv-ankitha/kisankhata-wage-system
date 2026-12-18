package com.kisankhata.dto;
import com.kisankhata.entity.Worker;


public record WorkerResponse(Long id, String fullName, String phone, boolean active) {

	public static WorkerResponse from(Worker worker) {
		return new WorkerResponse(worker.getId(), worker.getFullName(), worker.getPhone(), worker.isActive());
	}
}
