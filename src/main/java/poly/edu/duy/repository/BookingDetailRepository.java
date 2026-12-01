package poly.edu.duy.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import poly.edu.duy.entity.BookingDetail;

public interface BookingDetailRepository extends JpaRepository<BookingDetail, Integer> {

	List<BookingDetail> findByBookingId(Integer bookingId);

	@EntityGraph(attributePaths = { "booking", "busSeat" })
	List<BookingDetail> findByTripIdAndStatusIn(Integer tripId, List<String> statuses);

	boolean existsByTripIdAndBusSeatIdAndStatusIn(Integer tripId, Integer busSeatId, List<String> statuses);
}
