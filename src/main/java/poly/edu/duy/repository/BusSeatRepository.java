package poly.edu.duy.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import poly.edu.duy.entity.BusSeat;

public interface BusSeatRepository extends JpaRepository<BusSeat, Integer> {

	List<BusSeat> findByBusIdOrderBySeatNumberAsc(Integer busId);

	List<BusSeat> findByBusIdAndActiveTrueOrderBySeatNumberAsc(Integer busId);
}
