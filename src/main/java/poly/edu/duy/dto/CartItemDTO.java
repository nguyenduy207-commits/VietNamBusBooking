package poly.edu.duy.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartItemDTO implements Serializable {

	private static final long serialVersionUID = 1L;

	private String key; // tripId + "-" + busSeatId
	private Integer tripId;
	private Integer busSeatId;
	private String seatNumber;
	private String seatType;
	private String routeName;
	private String departureStation;
	private String arrivalStation;
	private LocalDateTime departureTime;
	private LocalDateTime arrivalTime;
	private String operatorName;
	private String busName;
	private String busType;
	private BigDecimal unitPrice;
	private String passengerName;
	private String passengerPhone;
	private LocalDateTime holdExpiresAt;
}
