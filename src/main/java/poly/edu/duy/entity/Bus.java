package poly.edu.duy.entity;

import java.util.ArrayList;
import java.util.List;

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
@ToString(exclude = { "operator", "seats" })
@Entity
@Table(name = "Buses")
public class Bus {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "Id")
	private Integer id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "OperatorId", nullable = false)
	private BusOperator operator;

	@Column(name = "BusName", nullable = false, length = 100)
	private String busName;

	@Column(name = "LicensePlate", nullable = false, unique = true, length = 20)
	private String licensePlate;

	@Column(name = "BusType", nullable = false, length = 50)
	private String busType;

	@Column(name = "SeatCapacity", nullable = false)
	private Integer seatCapacity;

	@Column(name = "Amenities", length = 255)
	private String amenities;

	@Column(name = "Description", length = 500)
	private String description;

	@Column(name = "Active", nullable = false)
	private Boolean active = true;

	@OneToMany(mappedBy = "bus", fetch = FetchType.LAZY)
	private List<BusSeat> seats = new ArrayList<>();
}
