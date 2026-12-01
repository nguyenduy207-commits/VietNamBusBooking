package poly.edu.duy.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import poly.edu.duy.entity.Account;

public interface AccountRepository extends JpaRepository<Account, Integer> {

	Optional<Account> findByUsername(String username);

	Optional<Account> findByEmail(String email);

	Optional<Account> findByResetToken(String resetToken);

	boolean existsByUsername(String username);

	boolean existsByEmail(String email);

	List<Account> findByRole(String role);
}
