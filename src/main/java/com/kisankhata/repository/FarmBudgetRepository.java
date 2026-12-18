package com.kisankhata.repository;
import com.kisankhata.entity.Farm;
import com.kisankhata.entity.FarmBudget;

import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FarmBudgetRepository extends JpaRepository<FarmBudget, Long> {

	@EntityGraph(attributePaths = "farm")
	List<FarmBudget> findAll();

	@EntityGraph(attributePaths = "farm")
	List<FarmBudget> findAllByFarm_IdOrderByPeriodStartDesc(Long farmId);
}
