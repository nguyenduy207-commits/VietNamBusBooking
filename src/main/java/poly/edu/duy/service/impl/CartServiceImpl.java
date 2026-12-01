package poly.edu.duy.service.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import poly.edu.duy.dto.CartItemDTO;
import poly.edu.duy.entity.Account;
import poly.edu.duy.entity.BookingDetail;
import poly.edu.duy.entity.BusSeat;
import poly.edu.duy.entity.SeatHold;
import poly.edu.duy.entity.Trip;
import poly.edu.duy.repository.BookingDetailRepository;
import poly.edu.duy.repository.BusSeatRepository;
import poly.edu.duy.repository.SeatHoldRepository;
import poly.edu.duy.repository.TripRepository;
import poly.edu.duy.service.CartService;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

	public static final String CART_SESSION_KEY = "cart";
	private static final int HOLD_MINUTES = 10;
	private static final List<String> ACTIVE_TICKET_STATUSES = List.of("PENDING", "CONFIRMED", "PAID");

	private final TripRepository tripRepository;
	private final BusSeatRepository busSeatRepository;
	private final BookingDetailRepository bookingDetailRepository;
	private final SeatHoldRepository seatHoldRepository;

	@Override
	@Transactional(readOnly = true)
	public List<CartItemDTO> getCartItems(HttpSession session) {
		List<CartItemDTO> items = getOrCreateSessionList(session);
		if (items.isEmpty()) {
			return items;
		}

		LocalDateTime now = LocalDateTime.now();
		Map<String, SeatHold> myActiveHolds = seatHoldRepository
				.findBySessionIdAndExpiresAtAfter(session.getId(), now)
				.stream()
				.collect(Collectors.toMap(
						h -> buildKey(h.getTrip().getId(), h.getBusSeat().getId()),
						h -> h,
						(a, b) -> a));

		Iterator<CartItemDTO> iterator = items.iterator();
		while (iterator.hasNext()) {
			CartItemDTO item = iterator.next();
			SeatHold hold = myActiveHolds.get(item.getKey());
			if (hold == null) {
				iterator.remove();
			} else {
				item.setHoldExpiresAt(hold.getExpiresAt());
			}
		}
		return new ArrayList<>(items);
	}

	@Override
	@Transactional
	public int addSeatsToCart(Integer tripId, List<Integer> seatIds, HttpSession session) {
		if (seatIds == null || seatIds.isEmpty()) {
			throw new IllegalArgumentException("Vui lòng chọn ít nhất một ghế trước khi thêm vào giỏ.");
		}

		LocalDateTime now = LocalDateTime.now();
		seatHoldRepository.deleteByExpiresAtBefore(now);

		Trip trip = tripRepository.findDetailById(tripId)
				.orElseThrow(() -> new IllegalArgumentException("Không tìm thấy chuyến xe."));

		if (!"OPEN".equals(trip.getStatus()) || !trip.getDepartureTime().isAfter(now)) {
			throw new IllegalStateException("Chuyến xe này đã đóng hoặc đã khởi hành.");
		}

		String sessionId = session.getId();
		Account currentUser = (session.getAttribute("user") instanceof Account acc) ? acc : null;
		LocalDateTime expiresAt = now.plusMinutes(HOLD_MINUTES);
		List<CartItemDTO> cart = getOrCreateSessionList(session);

		int addedCount = 0;
		for (Integer seatId : seatIds) {
			BusSeat seat = busSeatRepository.findById(seatId)
					.orElseThrow(() -> new IllegalArgumentException("Không tìm thấy thông tin ghế #" + seatId));

			if (!seat.getBus().getId().equals(trip.getBus().getId()) || !Boolean.TRUE.equals(seat.getActive())) {
				throw new IllegalStateException("Ghế " + seat.getSeatNumber() + " không hợp lệ cho chuyến xe này.");
			}

			validateSeatNotBooked(tripId, seat, now);
			lockOrRefreshSeatHold(trip, seat, sessionId, currentUser, now, expiresAt);

			String key = buildKey(tripId, seatId);
			boolean alreadyInCart = cart.stream().anyMatch(c -> c.getKey().equals(key));
			if (!alreadyInCart) {
				CartItemDTO item = new CartItemDTO(
						key,
						trip.getId(),
						seat.getId(),
						seat.getSeatNumber(),
						seat.getSeatType(),
						trip.getRoute().getName(),
						trip.getRoute().getDepartureStation(),
						trip.getRoute().getArrivalStation(),
						trip.getDepartureTime(),
						trip.getArrivalTime(),
						trip.getOperator().getFullName(),
						trip.getBus().getBusName(),
						trip.getBus().getBusType(),
						trip.getPrice(),
						currentUser != null ? currentUser.getFullName() : "",
						currentUser != null ? currentUser.getPhone() : "",
						expiresAt);
				cart.add(item);
				addedCount++;
			} else {
				cart.stream()
						.filter(c -> c.getKey().equals(key))
						.findFirst()
						.ifPresent(c -> c.setHoldExpiresAt(expiresAt));
			}
		}

		session.setAttribute(CART_SESSION_KEY, cart);
		return addedCount;
	}

	@Override
	public void updatePassengerInfo(String key, String passengerName, String passengerPhone, HttpSession session) {
		List<CartItemDTO> cart = getOrCreateSessionList(session);
		for (CartItemDTO item : cart) {
			if (item.getKey().equals(key)) {
				item.setPassengerName(passengerName == null ? "" : passengerName.trim());
				item.setPassengerPhone(passengerPhone == null ? "" : passengerPhone.trim());
				break;
			}
		}
		session.setAttribute(CART_SESSION_KEY, cart);
	}

	@Override
	@Transactional
	public void removeItem(String key, HttpSession session) {
		List<CartItemDTO> cart = getOrCreateSessionList(session);
		CartItemDTO target = cart.stream().filter(i -> i.getKey().equals(key)).findFirst().orElse(null);
		if (target != null) {
			seatHoldRepository.deleteByTripIdAndBusSeatIdAndSessionId(
					target.getTripId(),
					target.getBusSeatId(),
					session.getId());
			cart.remove(target);
			session.setAttribute(CART_SESSION_KEY, cart);
		}
	}

	@Override
	@Transactional
	public void clearCart(HttpSession session) {
		seatHoldRepository.deleteBySessionId(session.getId());
		session.removeAttribute(CART_SESSION_KEY);
	}

	@Override
	@Transactional(readOnly = true)
	public int getCartCount(HttpSession session) {
		return getCartItems(session).size();
	}

	@Override
	@Transactional(readOnly = true)
	public BigDecimal getTotalAmount(HttpSession session) {
		return getCartItems(session).stream()
				.map(CartItemDTO::getUnitPrice)
				.reduce(BigDecimal.ZERO, BigDecimal::add);
	}

	private void validateSeatNotBooked(Integer tripId, BusSeat seat, LocalDateTime now) {
		List<BookingDetail> details = bookingDetailRepository.findByTripIdAndStatusIn(tripId, ACTIVE_TICKET_STATUSES);
		for (BookingDetail detail : details) {
			if (detail.getBusSeat().getId().equals(seat.getId())) {
				if ("PENDING".equals(detail.getStatus())) {
					LocalDateTime bookingExpiresAt = detail.getBooking().getExpiresAt();
					if (bookingExpiresAt == null || bookingExpiresAt.isAfter(now)) {
						throw new IllegalStateException("Ghế " + seat.getSeatNumber() + " đang chờ khách khác thanh toán.");
					}
				} else {
					throw new IllegalStateException("Ghế " + seat.getSeatNumber() + " đã được đặt.");
				}
			}
		}
	}

	private void lockOrRefreshSeatHold(
			Trip trip,
			BusSeat seat,
			String sessionId,
			Account currentUser,
			LocalDateTime now,
			LocalDateTime expiresAt) {
		try {
			SeatHold hold = seatHoldRepository.findByTripIdAndBusSeatId(trip.getId(), seat.getId()).orElse(null);
			if (hold != null) {
				if (hold.getExpiresAt().isAfter(now) && !hold.getSessionId().equals(sessionId)) {
					throw new IllegalStateException("Ghế " + seat.getSeatNumber() + " đang được khách khác giữ tạm thời.");
				}
				hold.setSessionId(sessionId);
				hold.setAccount(currentUser);
				hold.setExpiresAt(expiresAt);
				seatHoldRepository.save(hold);
			} else {
				SeatHold newHold = new SeatHold();
				newHold.setTrip(trip);
				newHold.setBusSeat(seat);
				newHold.setSessionId(sessionId);
				newHold.setAccount(currentUser);
				newHold.setExpiresAt(expiresAt);
				newHold.setCreatedAt(now);
				seatHoldRepository.save(newHold);
			}
		} catch (DataIntegrityViolationException ex) {
			throw new IllegalStateException("Ghế " + seat.getSeatNumber() + " vừa được khách khác chọn. Vui lòng chọn ghế khác.");
		}
	}

	@SuppressWarnings("unchecked")
	private List<CartItemDTO> getOrCreateSessionList(HttpSession session) {
		Object attr = session.getAttribute(CART_SESSION_KEY);
		if (attr instanceof List<?>) {
			return (List<CartItemDTO>) attr;
		}
		List<CartItemDTO> fresh = new ArrayList<>();
		session.setAttribute(CART_SESSION_KEY, fresh);
		return fresh;
	}

	private String buildKey(Integer tripId, Integer busSeatId) {
		return tripId + "-" + busSeatId;
	}
}
