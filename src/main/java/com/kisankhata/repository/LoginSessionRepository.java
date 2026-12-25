package com.kisankhata.repository;
import com.kisankhata.entity.LoginSession;
import com.kisankhata.entity.Worker;

import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoginSessionRepository extends JpaRepository<LoginSession, Long> {

	@EntityGraph(attributePaths = {"user", "user.worker"})
	Optional<LoginSession> findByTokenHashAndExpiresAtAfter(String tokenHash, LocalDateTime now);

	void deleteByTokenHash(String tokenHash);

	void deleteAllByUser_Id(Long userId);
}
