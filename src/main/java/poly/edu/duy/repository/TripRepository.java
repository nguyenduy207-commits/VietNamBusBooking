package poly.edu.duy.repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import poly.edu.duy.entity.Trip;

public interface TripRepository extends JpaRepository<Trip, Integer> {

	List<Trip> findByRouteId(Integer routeId);

	List<Trip> findByStatus(String status);

	List<Trip> findByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice);

	List<Trip> findByOperatorIdOrderByDepartureTimeAsc(Integer operatorId);

	List<Trip> findByStatusAndDepartureTimeAfterOrderByDepartureTimeAsc(String status, LocalDateTime now);

	@EntityGraph(attributePaths = { "route", "route.category", "bus", "operator" })
	@Query("SELECT t FROM Trip t WHERE t.id = :id")
	Optional<Trip> findDetailById(@Param("id") Integer id);

	@EntityGraph(attributePaths = { "route", "bus", "operator" })
	@Query("""
			SELECT t FROM Trip t
			WHERE t.status = 'OPEN'
			  AND t.departureTime >= :now
			  AND t.availableSeats > 0
			ORDER BY t.departureTime ASC
			""")
	List<Trip> findUpcomingOpenTrips(@Param("now") LocalDateTime now, Pageable pageable);

	@EntityGraph(attributePaths = { "route", "bus", "operator" })
	@Query("""
			SELECT t FROM Trip t
			WHERE t.status = 'OPEN'
			  AND t.route.id = :routeId
			  AND t.id <> :excludeId
			  AND t.departureTime >= :now
			  AND t.availableSeats > 0
			ORDER BY t.departureTime ASC
			""")
	List<Trip> findSimilarTrips(
			@Param("routeId") Integer routeId,
			@Param("excludeId") Integer excludeId,
			@Param("now") LocalDateTime now,
			Pageable pageable);

	@EntityGraph(attributePaths = { "route", "bus", "operator" })
	@Query(value = """
			SELECT t FROM Trip t
			JOIN t.route r
			JOIN t.bus b
			JOIN t.operator o
			WHERE t.status = 'OPEN'
			  AND r.active = true
			  AND b.active = true
			  AND t.departureTime >= :minDeparture
			  AND (:dep IS NULL OR :dep = '' OR LOWER(r.departureProvince) LIKE LOWER(CONCAT('%', :dep, '%')))
			  AND (:arr IS NULL OR :arr = '' OR LOWER(r.arrivalProvince) LIKE LOWER(CONCAT('%', :arr, '%')))
			  AND (:startOfDay IS NULL OR t.departureTime >= :startOfDay)
			  AND (:endOfDay IS NULL OR t.departureTime <= :endOfDay)
			  AND (:minSeats IS NULL OR t.availableSeats >= :minSeats)
			  AND (:minPrice IS NULL OR t.price >= :minPrice)
			  AND (:maxPrice IS NULL OR t.price <= :maxPrice)
			  AND (:operatorId IS NULL OR o.id = :operatorId)
			  AND (:busType IS NULL OR :busType = '' OR b.busType = :busType)
			  AND (:fromHour IS NULL OR EXTRACT(HOUR FROM t.departureTime) >= :fromHour)
			  AND (:toHour IS NULL OR EXTRACT(HOUR FROM t.departureTime) <= :toHour)
			""",
			countQuery = """
			SELECT COUNT(t) FROM Trip t
			JOIN t.route r
			JOIN t.bus b
			JOIN t.operator o
			WHERE t.status = 'OPEN'
			  AND r.active = true
			  AND b.active = true
			  AND t.departureTime >= :minDeparture
			  AND (:dep IS NULL OR :dep = '' OR LOWER(r.departureProvince) LIKE LOWER(CONCAT('%', :dep, '%')))
			  AND (:arr IS NULL OR :arr = '' OR LOWER(r.arrivalProvince) LIKE LOWER(CONCAT('%', :arr, '%')))
			  AND (:startOfDay IS NULL OR t.departureTime >= :startOfDay)
			  AND (:endOfDay IS NULL OR t.departureTime <= :endOfDay)
			  AND (:minSeats IS NULL OR t.availableSeats >= :minSeats)
			  AND (:minPrice IS NULL OR t.price >= :minPrice)
			  AND (:maxPrice IS NULL OR t.price <= :maxPrice)
			  AND (:operatorId IS NULL OR o.id = :operatorId)
			  AND (:busType IS NULL OR :busType = '' OR b.busType = :busType)
			  AND (:fromHour IS NULL OR EXTRACT(HOUR FROM t.departureTime) >= :fromHour)
			  AND (:toHour IS NULL OR EXTRACT(HOUR FROM t.departureTime) <= :toHour)
			""")
	Page<Trip> searchTrips(
			@Param("dep") String dep,
			@Param("arr") String arr,
			@Param("minDeparture") LocalDateTime minDeparture,
			@Param("startOfDay") LocalDateTime startOfDay,
			@Param("endOfDay") LocalDateTime endOfDay,
			@Param("minSeats") Integer minSeats,
			@Param("minPrice") BigDecimal minPrice,
			@Param("maxPrice") BigDecimal maxPrice,
			@Param("operatorId") Integer operatorId,
			@Param("busType") String busType,
			@Param("fromHour") Integer fromHour,
			@Param("toHour") Integer toHour,
			Pageable pageable);
}
