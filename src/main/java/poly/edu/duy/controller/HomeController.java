package poly.edu.duy.controller;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import lombok.Data;
import lombok.RequiredArgsConstructor;
import poly.edu.duy.repository.AccountRepository;
import poly.edu.duy.repository.BookingRepository;
import poly.edu.duy.repository.BusCategoryRepository;
import poly.edu.duy.repository.BusRouteRepository;
import poly.edu.duy.repository.TripRepository;
import poly.edu.duy.service.RouteService;
import poly.edu.duy.service.TripService;

@Controller
@RequiredArgsConstructor
public class HomeController {

	private final RouteService routeService;
	private final TripService tripService;

	private final BusCategoryRepository busCategoryRepository;
	private final BusRouteRepository busRouteRepository;
	private final TripRepository tripRepository;
	private final AccountRepository accountRepository;
	private final BookingRepository bookingRepository;

	@GetMapping({ "/", "/home/index" })
	public String home(Model model) {
		model.addAttribute("message", "Chào mừng bạn đến với Vietnam Bus Booking — Đặt vé nhanh, hành trình mượt mà!");
		model.addAttribute("departureProvinces", routeService.findDepartureProvinces());
		model.addAttribute("arrivalProvinces", routeService.findArrivalProvinces());
		model.addAttribute("popularRoutes", routeService.findPopularRoutes(6));
		model.addAttribute("featuredTrips", tripService.findFeaturedTrips(6));
		model.addAttribute("operators", tripService.findActiveOperators());
		model.addAttribute("promotions", tripService.findCurrentPromotions());
		return "home/index";
	}

	@GetMapping("/home/about")
	public String about(Model model) {
		model.addAttribute("title", "Giới thiệu");
		return "home/about";
	}

	@GetMapping("/home/help")
	public String help(@RequestParam(value = "topic", required = false) String topic, Model model) {
		model.addAttribute("title", "Trợ giúp");
		model.addAttribute("topic", topic);
		if (!model.containsAttribute("feedbackForm")) {
			model.addAttribute("feedbackForm", new HelpFeedbackForm());
		}
		return "home/help";
	}

	@PostMapping("/home/help/feedback")
	public String submitFeedback(
			@ModelAttribute("feedbackForm") HelpFeedbackForm form,
			RedirectAttributes redirectAttributes) {
		redirectAttributes.addAttribute("topic", form.getTopic());
		redirectAttributes.addFlashAttribute("successMessage",
				"Đã tiếp nhận yêu cầu hỗ trợ từ " + form.getFullName() + " (chủ đề: " + form.getTopic() + ").");
		return "redirect:/home/help";
	}

	@GetMapping("/home/guide/{slug}")
	@ResponseBody
	public Map<String, Object> guidePreview(@PathVariable("slug") String slug) {
		Map<String, Object> response = new LinkedHashMap<>();
		response.put("status", "OK");
		response.put("slug", slug);
		response.put("timestamp", LocalDateTime.now().toString());
		response.put("note", "MVC check (@PathVariable + @ResponseBody)");
		return response;
	}

	@GetMapping("/home/db-check")
	@ResponseBody
	public Map<String, Object> dbCheck() {
		Map<String, Object> result = new LinkedHashMap<>();
		result.put("status", "CONNECTED");
		result.put("categories", busCategoryRepository.count());
		result.put("routes", busRouteRepository.count());
		result.put("trips", tripRepository.count());
		result.put("accounts", accountRepository.count());
		result.put("bookings", bookingRepository.count());
		result.put("openTrips", tripRepository.findByStatus("OPEN").size());
		return result;
	}

	@Data
	public static class HelpFeedbackForm {
		private String fullName = "";
		private String topic = "booking";
		private String content = "";
	}
}
