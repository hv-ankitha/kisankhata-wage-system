package com.kisankhata.service;
import com.kisankhata.entity.Worker;
import com.kisankhata.repository.WorkerRepository;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WorkerService {

	private final WorkerRepository workerRepository;

	public WorkerService(WorkerRepository workerRepository) {
		this.workerRepository = workerRepository;
	}

	@Transactional
	public Worker register(String fullName, String phone) {
		String normalizedName = requireText(fullName, "fullName");
		String normalizedPhone = requireText(phone, "phone");
		return workerRepository.save(new Worker(normalizedName, normalizedPhone));
	}

	@Transactional(readOnly = true)
	public List<Worker> list() {
		return workerRepository.findAll();
	}

	private String requireText(String value, String fieldName) {
		if (value == null || value.isBlank()) {
			throw new IllegalArgumentException(fieldName + " is required");
		}
		return value.trim();
	}
}
