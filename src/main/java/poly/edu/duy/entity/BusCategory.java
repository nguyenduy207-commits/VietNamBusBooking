package poly.edu.duy.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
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
@ToString(exclude = "routes")
@Entity
@Table(name = "BusCategories")
public class BusCategory {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "Id")
	private Integer id;

	@Column(name = "Name", nullable = false, unique = true, length = 100)
	private String name;

	@Column(name = "Description", length = 500)
	private String description;

	@Column(name = "Active", nullable = false)
	private Boolean active = true;

	@Column(name = "CreatedAt", nullable = false)
	private LocalDateTime createdAt = LocalDateTime.now();

	@OneToMany(mappedBy = "category", fetch = FetchType.LAZY)
	private List<BusRoute> routes = new ArrayList<>();
}
