package poly.edu.duy.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import poly.edu.duy.dto.SearchTripDTO;
import poly.edu.duy.dto.SeatStatusDTO;
import poly.edu.duy.entity.Trip;
import poly.edu.duy.service.RouteService;
import poly.edu.duy.service.TripService;

@Controller
@RequestMapping("/trip")
@RequiredArgsConstructor
public class TripController {

	private static final int PAGE_SIZE = 6;

	private final TripService tripService;
	private final RouteService routeService;

	@GetMapping("/index")
	public String index(@ModelAttribute("criteria") SearchTripDTO criteria, Model model) {
		Page<Trip> tripPage = tripService.searchTrips(criteria, PAGE_SIZE);

		model.addAttribute("tripPage", tripPage);
		model.addAttribute("departureProvinces", routeService.findDepartureProvinces());
		model.addAttribute("arrivalProvinces", routeService.findArrivalProvinces());
		model.addAttribute("operators", tripService.findActiveOperators());
		return "trip/index";
	}

	@GetMapping("/detail/{id}")
	public String detail(
			@PathVariable("id") Integer id,
			HttpSession session,
			Model model,
			RedirectAttributes redirectAttributes) {
		try {
			Trip trip = tripService.findDetailById(id);
			List<SeatStatusDTO> seatMap = tripService.getSeatMap(id, session.getId());
			List<Trip> similarTrips = tripService.findSimilarTrips(trip, 3);

			model.addAttribute("trip", trip);
			model.addAttribute("seatMap", seatMap);
			model.addAttribute("similarTrips", similarTrips);
			return "trip/detail";
		} catch (IllegalArgumentException ex) {
			redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
			return "redirect:/trip/index";
		}
	}
}
