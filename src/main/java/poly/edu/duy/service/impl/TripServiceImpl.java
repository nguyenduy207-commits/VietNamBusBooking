package poly.edu.duy.service.impl;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import poly.edu.duy.dto.SearchTripDTO;
import poly.edu.duy.dto.SeatStatusDTO;
import poly.edu.duy.entity.BookingDetail;
import poly.edu.duy.entity.BusOperator;
import poly.edu.duy.entity.BusSeat;
import poly.edu.duy.entity.Promotion;
import poly.edu.duy.entity.SeatHold;
import poly.edu.duy.entity.Trip;
import poly.edu.duy.repository.BookingDetailRepository;
import poly.edu.duy.repository.BusOperatorRepository;
import poly.edu.duy.repository.BusSeatRepository;
import poly.edu.duy.repository.PromotionRepository;
import poly.edu.duy.repository.SeatHoldRepository;
import poly.edu.duy.repository.TripRepository;
import poly.edu.duy.service.TripService;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TripServiceImpl implements TripService {

	private static final List<String> ACTIVE_TICKET_STATUSES = List.of("PENDING", "CONFIRMED", "PAID");

	private final TripRepository tripRepository;
	private final BusOperatorRepository busOperatorRepository;
	private final PromotionRepository promotionRepository;
	private final BusSeatRepository busSeatRepository;
	private final BookingDetailRepository bookingDetailRepository;
	private final SeatHoldRepository seatHoldRepository;

	@Override
	public List<Trip> findFeaturedTrips(int limit) {
		return tripRepository.findUpcomingOpenTrips(LocalDateTime.now(), PageRequest.of(0, limit));
	}

	@Override
	public List<BusOperator> findActiveOperators() {
		return busOperatorRepository.findByActiveTrue();
	}

	@Override
	public List<Promotion> findCurrentPromotions() {
		return promotionRepository.findCurrentPromotions(LocalDateTime.now());
	}

	@Override
	public Page<Trip> searchTrips(SearchTripDTO criteria, int pageSize) {
		LocalDateTime now = LocalDateTime.now();
		LocalDateTime startOfDay = criteria.getDate() != null ? criteria.getDate().atStartOfDay() : null;
		LocalDateTime endOfDay = criteria.getDate() != null ? criteria.getDate().atTime(LocalTime.MAX) : null;

		Integer fromHour = null;
		Integer toHour = null;
		if (criteria.getTimeSlot() != null) {
			switch (criteria.getTimeSlot()) {
				case "MORNING" -> { fromHour = 5; toHour = 11; }
				case "AFTERNOON" -> { fromHour = 12; toHour = 17; }
				case "EVENING" -> { fromHour = 18; toHour = 23; }
				case "NIGHT" -> { fromHour = 0; toHour = 4; }
				default -> { }
			}
		}

		Sort sortSpec = switch (criteria.getSort() != null ? criteria.getSort() : "time_asc") {
			case "price_asc" -> Sort.by(Sort.Direction.ASC, "price");
			case "price_desc" -> Sort.by(Sort.Direction.DESC, "price");
			case "time_desc" -> Sort.by(Sort.Direction.DESC, "departureTime");
			default -> Sort.by(Sort.Direction.ASC, "departureTime");
		};

		int safePage = Math.max(0, criteria.getPage());
		return tripRepository.searchTrips(
				trimOrNull(criteria.getDep()),
				trimOrNull(criteria.getArr()),
				now,
				startOfDay,
				endOfDay,
				criteria.getEffectivePassengers(),
				criteria.getMinPrice(),
				criteria.getMaxPrice(),
				criteria.getOperatorId(),
				trimOrNull(criteria.getBusType()),
				fromHour,
				toHour,
				PageRequest.of(safePage, pageSize, sortSpec));
	}

	@Override
	public Trip findDetailById(Integer id) {
		return tripRepository.findDetailById(id)
				.orElseThrow(() -> new IllegalArgumentException("Không tìm thấy chuyến xe mã #" + id));
	}

	@Override
	public List<Trip> findSimilarTrips(Trip trip, int limit) {
		return tripRepository.findSimilarTrips(
				trip.getRoute().getId(),
				trip.getId(),
				LocalDateTime.now(),
				PageRequest.of(0, limit));
	}

	@Override
	public List<SeatStatusDTO> getSeatMap(Integer tripId, String sessionId) {
		Trip trip = findDetailById(tripId);
		LocalDateTime now = LocalDateTime.now();

		List<BusSeat> seats = busSeatRepository.findByBusIdOrderBySeatNumberAsc(trip.getBus().getId());
		List<BookingDetail> activeDetails = bookingDetailRepository.findByTripIdAndStatusIn(tripId, ACTIVE_TICKET_STATUSES);
		List<SeatHold> activeHolds = seatHoldRepository.findByTripIdAndExpiresAtAfter(tripId, now);

		Map<Integer, String> seatStateMap = new HashMap<>();

		for (BookingDetail detail : activeDetails) {
			Integer seatId = detail.getBusSeat().getId();
			if ("PENDING".equals(detail.getStatus())) {
				LocalDateTime expiresAt = detail.getBooking().getExpiresAt();
				if (expiresAt == null || expiresAt.isAfter(now)) {
					seatStateMap.put(seatId, "LOCKED");
				}
			} else {
				seatStateMap.put(seatId, "BOOKED");
			}
		}

		for (SeatHold hold : activeHolds) {
			Integer seatId = hold.getBusSeat().getId();
			if (!"BOOKED".equals(seatStateMap.get(seatId))) {
				if (sessionId != null && sessionId.equals(hold.getSessionId())) {
					seatStateMap.put(seatId, "LOCKED_BY_ME");
				} else {
					seatStateMap.put(seatId, "LOCKED");
				}
			}
		}

		return seats.stream()
				.map(seat -> {
					String status;
					if (!Boolean.TRUE.equals(seat.getActive())) {
						status = "DISABLED";
					} else {
						status = seatStateMap.getOrDefault(seat.getId(), "AVAILABLE");
					}
					return new SeatStatusDTO(seat.getId(), seat.getSeatNumber(), seat.getSeatType(), status, trip.getPrice());
				})
				.toList();
	}

	private String trimOrNull(String value) {
		if (value == null) {
			return null;
		}
		String trimmed = value.trim();
		return trimmed.isEmpty() ? null : trimmed;
	}
}
