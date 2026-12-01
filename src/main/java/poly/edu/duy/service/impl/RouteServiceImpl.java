package poly.edu.duy.service.impl;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import poly.edu.duy.entity.BusCategory;
import poly.edu.duy.entity.BusRoute;
import poly.edu.duy.repository.BusCategoryRepository;
import poly.edu.duy.repository.BusRouteRepository;
import poly.edu.duy.service.RouteService;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RouteServiceImpl implements RouteService {

	private final BusCategoryRepository busCategoryRepository;
	private final BusRouteRepository busRouteRepository;

	@Override
	public List<BusCategory> findActiveCategories() {
		return busCategoryRepository.findByActiveTrue();
	}

	@Override
	public List<BusRoute> findPopularRoutes(int limit) {
		return busRouteRepository.findByActiveTrue(PageRequest.of(0, limit, Sort.by("id").ascending())).getContent();
	}

	@Override
	public List<String> findDepartureProvinces() {
		return busRouteRepository.findDistinctDepartureProvinces();
	}

	@Override
	public List<String> findArrivalProvinces() {
		return busRouteRepository.findDistinctArrivalProvinces();
	}

	@Override
	public Page<BusRoute> searchActiveRoutes(String keyword, Integer categoryId, int page, int size) {
		int safePage = Math.max(0, page);
		String trimmed = keyword == null ? null : keyword.trim();
		return busRouteRepository.searchActiveRoutes(
				trimmed,
				categoryId,
				PageRequest.of(safePage, size, Sort.by("id").ascending()));
	}
}
