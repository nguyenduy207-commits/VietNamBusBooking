package poly.edu.duy.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import poly.edu.duy.entity.Promotion;

public interface PromotionRepository extends JpaRepository<Promotion, Integer> {

	Optional<Promotion> findByCodeIgnoreCaseAndActiveTrue(String code);

	List<Promotion> findByActiveTrue();

	@Query("""
			SELECT p FROM Promotion p
			WHERE p.active = true
			  AND p.startDate <= :now
			  AND p.endDate >= :now
			ORDER BY p.endDate ASC
			""")
	List<Promotion> findCurrentPromotions(@Param("now") LocalDateTime now);
}
