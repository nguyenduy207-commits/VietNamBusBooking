package poly.edu.duy.entity;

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
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = { "trip", "busSeat", "account" })
@Entity
@Table(name = "SeatHolds", uniqueConstraints = {
		@UniqueConstraint(name = "UQ_SeatHolds_Trip_Seat", columnNames = { "TripId", "BusSeatId" })
})
public class SeatHold {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "Id")
	private Integer id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "TripId", nullable = false)
	private Trip trip;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "BusSeatId", nullable = false)
	private BusSeat busSeat;

	@Column(name = "SessionId", nullable = false, length = 100)
	private String sessionId;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "AccountId")
	private Account account;

	@Column(name = "ExpiresAt", nullable = false)
	private LocalDateTime expiresAt;

	@Column(name = "CreatedAt", nullable = false)
	private LocalDateTime createdAt = LocalDateTime.now();
}
