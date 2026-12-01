package poly.edu.duy.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import lombok.Data;

@Data
public class SearchTripDTO {

	private String dep;
	private String arr;

	@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	private LocalDate date;

	private Integer passengers = 1;
	private BigDecimal minPrice;
	private BigDecimal maxPrice;
	private Integer operatorId;
	private String busType;
	private String timeSlot;
	private String sort = "time_asc";
	private int page = 0;

	public int getEffectivePassengers() {
		return (passengers == null || passengers < 1) ? 1 : passengers;
	}
}
