package poly.edu.duy.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import poly.edu.duy.entity.Bus;

public interface BusRepository extends JpaRepository<Bus, Integer> {

	List<Bus> findByActiveTrue();

	List<Bus> findByOperatorId(Integer operatorId);

	boolean existsByLicensePlateIgnoreCase(String licensePlate);
}
