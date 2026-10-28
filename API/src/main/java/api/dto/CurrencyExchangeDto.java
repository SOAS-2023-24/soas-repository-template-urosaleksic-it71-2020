package api.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CurrencyExchangeDto {

	private String from;
	private String to;
	private BigDecimal exchangeValue;
	private String instancePort;

	public CurrencyExchangeDto(String from, String to, BigDecimal exchangeValue) {
		super();
		this.from = from;
		this.to = to;
		this.exchangeValue = exchangeValue;
	}

}
