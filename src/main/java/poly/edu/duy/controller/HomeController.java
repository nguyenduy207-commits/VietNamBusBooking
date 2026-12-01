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

@Controller
public class HomeController {

	@GetMapping({ "/", "/home/index" })
	public String home(Model model) {
		model.addAttribute("message", "Chào mừng bạn đến với Vietnam Bus Booking — Đặt vé nhanh, hành trình mượt mà!");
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
		response.put("note", "Phase 1 MVC check (@PathVariable + @ResponseBody)");
		return response;
	}

	@Data
	public static class HelpFeedbackForm {
		private String fullName = "";
		private String topic = "booking";
		private String content = "";
	}
}
