package poly.edu.duy.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import poly.edu.duy.entity.SeatHold;

public interface SeatHoldRepository extends JpaRepository<SeatHold, Integer> {

	@EntityGraph(attributePaths = { "busSeat" })
	List<SeatHold> findByTripIdAndExpiresAtAfter(Integer tripId, LocalDateTime now);

	Optional<SeatHold> findByTripIdAndBusSeatId(Integer tripId, Integer busSeatId);

	List<SeatHold> findBySessionIdAndExpiresAtAfter(String sessionId, LocalDateTime now);

	void deleteByExpiresAtBefore(LocalDateTime now);

	void deleteByTripIdAndBusSeatIdAndSessionId(Integer tripId, Integer busSeatId, String sessionId);

	void deleteBySessionId(String sessionId);
}
