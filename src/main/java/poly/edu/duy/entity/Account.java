package poly.edu.duy.entity;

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
@ToString(exclude = { "password", "resetToken" })
@Entity
@Table(name = "Accounts")
public class Account {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "Id")
	private Integer id;

	@Column(name = "Username", nullable = false, unique = true, length = 50)
	private String username;

	@Column(name = "Password", nullable = false, length = 255)
	private String password;

	@Column(name = "FullName", nullable = false, length = 100)
	private String fullName;

	@Column(name = "Email", nullable = false, unique = true, length = 120)
	private String email;

	@Column(name = "Phone", nullable = false, length = 15)
	private String phone;

	@Column(name = "Address", length = 255)
	private String address;

	@Column(name = "Role", nullable = false, length = 20)
	private String role = "STUDENT";

	@Column(name = "Active", nullable = false)
	private Boolean active = true;

	@Column(name = "ResetToken", length = 100)
	private String resetToken;

	@Column(name = "ResetTokenExpiry")
	private LocalDateTime resetTokenExpiry;

	@Column(name = "CreatedAt", nullable = false)
	private LocalDateTime createdAt = LocalDateTime.now();
}
