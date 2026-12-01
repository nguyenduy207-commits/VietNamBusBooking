package poly.edu.duy.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import poly.edu.duy.dto.CartItemDTO;
import poly.edu.duy.service.CartService;

@Controller
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

	private final CartService cartService;

	@GetMapping("/index")
	public String index(HttpSession session, Model model) {
		List<CartItemDTO> items = cartService.getCartItems(session);
		BigDecimal totalAmount = cartService.getTotalAmount(session);
		model.addAttribute("cartItems", items);
		model.addAttribute("totalAmount", totalAmount);
		return "cart/index";
	}

	@PostMapping("/add/{id}")
	public String addPost(
			@PathVariable("id") Integer tripId,
			@RequestParam(value = "seatIds", required = false) List<Integer> seatIds,
			HttpSession session,
			RedirectAttributes redirectAttributes) {
		return handleAddToCart(tripId, seatIds, session, redirectAttributes);
	}

	@GetMapping("/add/{id}")
	public String addGet(
			@PathVariable("id") Integer tripId,
			@RequestParam(value = "seatIds", required = false) List<Integer> seatIds,
			HttpSession session,
			RedirectAttributes redirectAttributes) {
		return handleAddToCart(tripId, seatIds, session, redirectAttributes);
	}

	@PostMapping("/update")
	public String update(
			@RequestParam("key") String key,
			@RequestParam("passengerName") String passengerName,
			@RequestParam("passengerPhone") String passengerPhone,
			HttpSession session,
			RedirectAttributes redirectAttributes) {
		cartService.updatePassengerInfo(key, passengerName, passengerPhone, session);
		redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật thông tin hành khách cho vé.");
		return "redirect:/cart/index";
	}

	@GetMapping("/remove/{id}")
	public String remove(
			@PathVariable("id") String key,
			HttpSession session,
			RedirectAttributes redirectAttributes) {
		cartService.removeItem(key, session);
		redirectAttributes.addFlashAttribute("successMessage", "Đã xóa vé khỏi giỏ và giải phóng ghế.");
		return "redirect:/cart/index";
	}

	@GetMapping("/clear")
	public String clear(HttpSession session, RedirectAttributes redirectAttributes) {
		cartService.clearCart(session);
		redirectAttributes.addFlashAttribute("successMessage", "Đã xóa toàn bộ giỏ vé.");
		return "redirect:/cart/index";
	}

	@ResponseBody
	@GetMapping("/info")
	public Map<String, Object> getInfo(HttpSession session) {
		return Map.of(
				"count", cartService.getCartCount(session),
				"amount", cartService.getTotalAmount(session));
	}

	private String handleAddToCart(
			Integer tripId,
			List<Integer> seatIds,
			HttpSession session,
			RedirectAttributes redirectAttributes) {
		try {
			int added = cartService.addSeatsToCart(tripId, seatIds, session);
			redirectAttributes.addFlashAttribute("successMessage",
					added > 0
							? "Đã giữ tạm thời và thêm " + added + " vé vào giỏ (hiệu lực 10 phút)."
							: "Đã gia hạn thời gian giữ ghế trong giỏ của bạn.");
			return "redirect:/cart/index";
		} catch (IllegalArgumentException | IllegalStateException ex) {
			redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
			return "redirect:/trip/detail/" + tripId;
		}
	}
}
