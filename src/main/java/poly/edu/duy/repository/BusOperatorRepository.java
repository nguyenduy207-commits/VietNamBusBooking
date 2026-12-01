package poly.edu.duy.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import poly.edu.duy.entity.BusOperator;

public interface BusOperatorRepository extends JpaRepository<BusOperator, Integer> {

	List<BusOperator> findByActiveTrue();

	Optional<BusOperator> findByAccountId(Integer accountId);
}
