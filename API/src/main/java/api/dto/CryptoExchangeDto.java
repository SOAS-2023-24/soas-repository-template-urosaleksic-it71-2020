package api.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CryptoExchangeDto {

	private String from;
	private String to;
	private BigDecimal exchangeValue;
	private String instancePort;


	public CryptoExchangeDto(String from, String to, BigDecimal exchangeValue) {
		super();
		this.from = from;
		this.to = to;
		this.exchangeValue = exchangeValue;
	}
}
