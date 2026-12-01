package poly.edu.duy.controller;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import poly.edu.duy.service.CartService;

@ControllerAdvice
@RequiredArgsConstructor
public class GlobalModelAdvice {

	private final CartService cartService;

	@ModelAttribute("cartCount")
	public int cartCount(HttpServletRequest request) {
		HttpSession session = request.getSession(false);
		if (session == null) {
			return 0;
		}
		return cartService.getCartCount(session);
	}
}
