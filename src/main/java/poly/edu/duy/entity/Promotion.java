package poly.edu.duy.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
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
@ToString
@Entity
@Table(name = "Promotions")
public class Promotion {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "Id")
	private Integer id;

	@Column(name = "Code", nullable = false, unique = true, length = 30)
	private String code;

	@Column(name = "Name", nullable = false, length = 150)
	private String name;

	@Column(name = "DiscountType", nullable = false, length = 20)
	private String discountType;

	@Column(name = "DiscountValue", nullable = false, precision = 18, scale = 2)
	private BigDecimal discountValue;

	@Column(name = "StartDate", nullable = false)
	private LocalDateTime startDate;

	@Column(name = "EndDate", nullable = false)
	private LocalDateTime endDate;

	@Column(name = "Active", nullable = false)
	private Boolean active = true;
}
