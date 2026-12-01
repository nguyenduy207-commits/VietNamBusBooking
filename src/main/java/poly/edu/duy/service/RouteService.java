package poly.edu.duy.service;

import java.util.List;

import org.springframework.data.domain.Page;

import poly.edu.duy.entity.BusCategory;
import poly.edu.duy.entity.BusRoute;

public interface RouteService {

	List<BusCategory> findActiveCategories();

	List<BusRoute> findPopularRoutes(int limit);

	List<String> findDepartureProvinces();

	List<String> findArrivalProvinces();

	Page<BusRoute> searchActiveRoutes(String keyword, Integer categoryId, int page, int size);
}
