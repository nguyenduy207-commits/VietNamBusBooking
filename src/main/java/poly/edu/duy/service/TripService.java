package poly.edu.duy.service;

import java.util.List;

import org.springframework.data.domain.Page;

import poly.edu.duy.dto.SearchTripDTO;
import poly.edu.duy.dto.SeatStatusDTO;
import poly.edu.duy.entity.BusOperator;
import poly.edu.duy.entity.Promotion;
import poly.edu.duy.entity.Trip;

public interface TripService {

	List<Trip> findFeaturedTrips(int limit);

	List<BusOperator> findActiveOperators();

	List<Promotion> findCurrentPromotions();

	Page<Trip> searchTrips(SearchTripDTO criteria, int pageSize);

	Trip findDetailById(Integer id);

	List<Trip> findSimilarTrips(Trip trip, int limit);

	List<SeatStatusDTO> getSeatMap(Integer tripId, String sessionId);
}
