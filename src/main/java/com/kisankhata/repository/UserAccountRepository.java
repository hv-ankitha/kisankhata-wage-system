package com.kisankhata.repository;
import com.kisankhata.entity.UserAccount;
import com.kisankhata.entity.UserRole;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {

	Optional<UserAccount> findByUsername(String username);

	List<UserAccount> findAllByRoleAndActiveTrue(UserRole role);

	Optional<UserAccount> findByWorker_Id(Long workerId);

	boolean existsByUsernameAndIdNot(String username, Long userId);

	@Override
	@EntityGraph(attributePaths = "worker")
	List<UserAccount> findAll();
}
