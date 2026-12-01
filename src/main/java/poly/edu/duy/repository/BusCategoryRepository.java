package poly.edu.duy.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import poly.edu.duy.entity.BusCategory;

public interface BusCategoryRepository extends JpaRepository<BusCategory, Integer> {

	List<BusCategory> findByActiveTrue();

	List<BusCategory> findByNameContainingIgnoreCase(String name);

	boolean existsByNameIgnoreCase(String name);
}
