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
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = "category")
@Entity
@Table(name = "BusRoutes")
public class BusRoute {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "Id")
	private Integer id;

	@Column(name = "Name", nullable = false, length = 150)
	private String name;

	@Column(name = "DepartureProvince", nullable = false, length = 100)
	private String departureProvince;

	@Column(name = "ArrivalProvince", nullable = false, length = 100)
	private String arrivalProvince;

	@Column(name = "DepartureStation", nullable = false, length = 150)
	private String departureStation;

	@Column(name = "ArrivalStation", nullable = false, length = 150)
	private String arrivalStation;

	@Column(name = "Distance", nullable = false)
	private Integer distance;

	@Column(name = "EstimatedDuration", nullable = false)
	private Integer estimatedDuration;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "CategoryId", nullable = false)
	private BusCategory category;

	@Column(name = "ImageUrl", length = 500)
	private String imageUrl;

	@Column(name = "Active", nullable = false)
	private Boolean active = true;

	@Column(name = "Description", length = 1000)
	private String description;
}
