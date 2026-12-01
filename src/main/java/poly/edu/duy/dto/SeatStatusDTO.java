package poly.edu.duy.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SeatStatusDTO {

	private Integer seatId;
	private String seatNumber;
	private String seatType;
	private String status; // AVAILABLE, BOOKED, LOCKED, LOCKED_BY_ME, DISABLED
	private BigDecimal price;
}
