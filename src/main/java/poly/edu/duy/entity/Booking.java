package poly.edu.duy.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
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
@ToString(exclude = { "account", "promotion", "details", "payments" })
@Entity
@Table(name = "Bookings")
public class Booking {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "Id")
	private Integer id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "AccountId", nullable = false)
	private Account account;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "PromotionId")
	private Promotion promotion;

	@Column(name = "BookingCode", nullable = false, unique = true, length = 30)
	private String bookingCode;

	@Column(name = "BookingDate", nullable = false)
	private LocalDateTime bookingDate = LocalDateTime.now();

	@Column(name = "TotalAmount", nullable = false, precision = 18, scale = 2)
	private BigDecimal totalAmount;

	@Column(name = "DiscountAmount", nullable = false, precision = 18, scale = 2)
	private BigDecimal discountAmount = BigDecimal.ZERO;

	@Column(name = "PaymentStatus", nullable = false, length = 20)
	private String paymentStatus = "UNPAID";

	@Column(name = "BookingStatus", nullable = false, length = 20)
	private String bookingStatus = "PENDING";

	@Column(name = "ExpiresAt")
	private LocalDateTime expiresAt;

	@Column(name = "Note", length = 255)
	private String note;

	@OneToMany(mappedBy = "booking", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
	private List<BookingDetail> details = new ArrayList<>();

	@OneToMany(mappedBy = "booking", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
	private List<Payment> payments = new ArrayList<>();
}
