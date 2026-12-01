package poly.edu.duy.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import poly.edu.duy.entity.BusRoute;

public interface BusRouteRepository extends JpaRepository<BusRoute, Integer> {

	List<BusRoute> findByActiveTrue();

	List<BusRoute> findByNameContainingIgnoreCase(String name);

	Page<BusRoute> findByActiveTrue(Pageable pageable);

	List<BusRoute> findByCategoryIdAndActiveTrue(Integer categoryId);

	@Query("SELECT DISTINCT r.departureProvince FROM BusRoute r WHERE r.active = true ORDER BY r.departureProvince")
	List<String> findDistinctDepartureProvinces();

	@Query("SELECT DISTINCT r.arrivalProvince FROM BusRoute r WHERE r.active = true ORDER BY r.arrivalProvince")
	List<String> findDistinctArrivalProvinces();

	@EntityGraph(attributePaths = { "category" })
	@Query("""
			SELECT r FROM BusRoute r
			WHERE r.active = true
			  AND (:categoryId IS NULL OR r.category.id = :categoryId)
			  AND (:keyword IS NULL OR :keyword = ''
			       OR LOWER(r.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
			       OR LOWER(r.departureProvince) LIKE LOWER(CONCAT('%', :keyword, '%'))
			       OR LOWER(r.arrivalProvince) LIKE LOWER(CONCAT('%', :keyword, '%')))
			""")
	Page<BusRoute> searchActiveRoutes(
			@Param("keyword") String keyword,
			@Param("categoryId") Integer categoryId,
			Pageable pageable);
}
