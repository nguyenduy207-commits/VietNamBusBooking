package poly.edu.duy.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import poly.edu.duy.entity.Booking;

public interface BookingRepository extends JpaRepository<Booking, Integer> {

	Optional<Booking> findByBookingCode(String bookingCode);

	List<Booking> findByAccountUsernameOrderByBookingDateDesc(String username);

	List<Booking> findByAccountIdOrderByBookingDateDesc(Integer accountId);

	List<Booking> findByBookingStatusAndExpiresAtBefore(String bookingStatus, LocalDateTime now);
}
