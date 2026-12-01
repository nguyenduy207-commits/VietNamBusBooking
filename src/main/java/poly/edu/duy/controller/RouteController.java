package poly.edu.duy.controller;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import lombok.RequiredArgsConstructor;
import poly.edu.duy.entity.BusRoute;
import poly.edu.duy.service.RouteService;

@Controller
@RequestMapping("/route")
@RequiredArgsConstructor
public class RouteController {

	private static final int PAGE_SIZE = 6;

	private final RouteService routeService;

	@GetMapping("/index")
	public String index(
			@RequestParam(value = "keyword", required = false) String keyword,
			@RequestParam(value = "categoryId", required = false) Integer categoryId,
			@RequestParam(value = "page", defaultValue = "0") int page,
			Model model) {

		Page<BusRoute> routePage = routeService.searchActiveRoutes(keyword, categoryId, page, PAGE_SIZE);

		model.addAttribute("routePage", routePage);
		model.addAttribute("categories", routeService.findActiveCategories());
		model.addAttribute("keyword", keyword);
		model.addAttribute("categoryId", categoryId);
		return "route/index";
	}
}
