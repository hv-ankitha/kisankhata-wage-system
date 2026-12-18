package com.kisankhata.repository;
import com.kisankhata.entity.Farm;
import com.kisankhata.entity.Field;

import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FieldRepository extends JpaRepository<Field, Long> {

	@EntityGraph(attributePaths = "farm")
	List<Field> findAll();

	@EntityGraph(attributePaths = "farm")
	List<Field> findAllByFarm_IdOrderByName(Long farmId);
}
