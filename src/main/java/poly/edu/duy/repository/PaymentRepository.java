package poly.edu.duy.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import poly.edu.duy.entity.Payment;

public interface PaymentRepository extends JpaRepository<Payment, Integer> {

	List<Payment> findByBookingIdOrderByPaymentDateDesc(Integer bookingId);
}
