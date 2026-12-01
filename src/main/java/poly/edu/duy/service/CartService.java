package poly.edu.duy.service;

import java.util.List;

import jakarta.servlet.http.HttpSession;
import poly.edu.duy.dto.CartItemDTO;

public interface CartService {

	List<CartItemDTO> getCartItems(HttpSession session);

	int addSeatsToCart(Integer tripId, List<Integer> seatIds, HttpSession session);

	void updatePassengerInfo(String key, String passengerName, String passengerPhone, HttpSession session);

	void removeItem(String key, HttpSession session);

	void clearCart(HttpSession session);

	int getCartCount(HttpSession session);

	java.math.BigDecimal getTotalAmount(HttpSession session);
}
