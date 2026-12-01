package poly.edu.duy.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = "booking")
@Entity
@Table(name = "Payments")
public class Payment {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "Id")
	private Integer id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "BookingId", nullable = false)
	private Booking booking;

	@Column(name = "PaymentMethod", nullable = false, length = 30)
	private String paymentMethod;

	@Column(name = "Amount", nullable = false, precision = 18, scale = 2)
	private BigDecimal amount;

	@Column(name = "TransactionCode", unique = true, length = 60)
	private String transactionCode;

	@Column(name = "PaymentStatus", nullable = false, length = 20)
	private String paymentStatus = "PENDING";

	@Column(name = "PaymentDate", nullable = false)
	private LocalDateTime paymentDate = LocalDateTime.now();
}
