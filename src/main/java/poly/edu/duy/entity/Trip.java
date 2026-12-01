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
import jakarta.persistence.Version;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = { "route", "bus", "operator" })
@Entity
@Table(name = "Trips")
public class Trip {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "Id")
	private Integer id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "RouteId", nullable = false)
	private BusRoute route;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "BusId", nullable = false)
	private Bus bus;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "OperatorId", nullable = false)
	private BusOperator operator;

	@Column(name = "DepartureTime", nullable = false)
	private LocalDateTime departureTime;

	@Column(name = "ArrivalTime", nullable = false)
	private LocalDateTime arrivalTime;

	@Column(name = "Price", nullable = false, precision = 18, scale = 2)
	private BigDecimal price;

	@Column(name = "AvailableSeats", nullable = false)
	private Integer availableSeats;

	@Column(name = "Status", nullable = false, length = 20)
	private String status = "OPEN";

	@Column(name = "CreatedAt", nullable = false)
	private LocalDateTime createdAt = LocalDateTime.now();

	@Version
	@Column(name = "Version", nullable = false)
	private Integer version = 0;
}
