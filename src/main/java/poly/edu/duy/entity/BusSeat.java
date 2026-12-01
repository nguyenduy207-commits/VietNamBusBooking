package poly.edu.duy.entity;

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
@ToString(exclude = "bus")
@Entity
@Table(name = "BusSeats", uniqueConstraints = {
		@UniqueConstraint(name = "UQ_BusSeats_Bus_SeatNumber", columnNames = { "BusId", "SeatNumber" })
})
public class BusSeat {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "Id")
	private Integer id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "BusId", nullable = false)
	private Bus bus;

	@Column(name = "SeatNumber", nullable = false, length = 10)
	private String seatNumber;

	@Column(name = "SeatType", nullable = false, length = 30)
	private String seatType = "NORMAL";

	@Column(name = "Active", nullable = false)
	private Boolean active = true;
}
