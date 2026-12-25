package com.kisankhata.repository;
import com.kisankhata.entity.Farm;
import com.kisankhata.entity.Job;

import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobRepository extends JpaRepository<Job, Long> {

	@EntityGraph(attributePaths = "farm")
	List<Job> findAll();

	@EntityGraph(attributePaths = "farm")
	List<Job> findAllByFarm_IdOrderByName(Long farmId);
}
