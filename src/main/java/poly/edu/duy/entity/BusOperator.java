package poly.edu.duy.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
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
@ToString(exclude = "account")
@Entity
@Table(name = "BusOperators")
public class BusOperator {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "Id")
	private Integer id;

	@Column(name = "FullName", nullable = false, length = 100)
	private String fullName;

	@Column(name = "Phone", nullable = false, length = 15)
	private String phone;

	@Column(name = "Email", nullable = false, length = 120)
	private String email;

	@Column(name = "Position", nullable = false, length = 100)
	private String position;

	@Column(name = "Active", nullable = false)
	private Boolean active = true;

	@OneToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "AccountId", unique = true)
	private Account account;
}
