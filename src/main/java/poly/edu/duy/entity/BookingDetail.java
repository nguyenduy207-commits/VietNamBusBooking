package poly.edu.duy.entity;

import java.math.BigDecimal;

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
@ToString(exclude = { "booking", "trip", "busSeat" })
@Entity
@Table(name = "BookingDetails")
public class BookingDetail {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "Id")
	private Integer id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "BookingId", nullable = false)
	private Booking booking;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "TripId", nullable = false)
	private Trip trip;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "BusSeatId", nullable = false)
	private BusSeat busSeat;

	@Column(name = "PassengerName", nullable = false, length = 100)
	private String passengerName;

	@Column(name = "PassengerPhone", nullable = false, length = 15)
	private String passengerPhone;

	@Column(name = "UnitPrice", nullable = false, precision = 18, scale = 2)
	private BigDecimal unitPrice;

	@Column(name = "Status", nullable = false, length = 20)
	private String status = "PENDING";
}
