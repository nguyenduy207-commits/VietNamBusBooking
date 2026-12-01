package poly.edu.duy.service.impl;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import poly.edu.duy.entity.Booking;
import poly.edu.duy.entity.BookingDetail;
import poly.edu.duy.entity.Trip;
import poly.edu.duy.repository.BookingRepository;
import poly.edu.duy.repository.SeatHoldRepository;
import poly.edu.duy.repository.TripRepository;

@Component
@RequiredArgsConstructor
public class SeatExpirationScheduler {

	private final SeatHoldRepository seatHoldRepository;
	private final BookingRepository bookingRepository;
	private final TripRepository tripRepository;

	@Scheduled(fixedRate = 60000)
	@Transactional
	public void releaseExpiredSeats() {
		LocalDateTime now = LocalDateTime.now();

		// 1. Giải phóng ghế giữ tạm thời trong giỏ đã hết hạn (10 phút)
		seatHoldRepository.deleteByExpiresAtBefore(now);

		// 2. Giải phóng các đơn PENDING quá hạn thanh toán và hoàn lại số ghế trống
		List<Booking> expiredBookings = bookingRepository.findByBookingStatusAndExpiresAtBefore("PENDING", now);
		for (Booking booking : expiredBookings) {
			booking.setBookingStatus("EXPIRED");
			booking.setPaymentStatus("FAILED");
			for (BookingDetail detail : booking.getDetails()) {
				if ("PENDING".equals(detail.getStatus())) {
					detail.setStatus("EXPIRED");
					Trip trip = detail.getTrip();
					trip.setAvailableSeats(trip.getAvailableSeats() + 1);
					if ("FULL".equals(trip.getStatus())) {
						trip.setStatus("OPEN");
					}
					tripRepository.save(trip);
				}
			}
			bookingRepository.save(booking);
		}
	}
}
