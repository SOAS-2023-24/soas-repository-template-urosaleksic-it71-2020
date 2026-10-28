package currencyExchange.model;

import java.io.Serializable;
import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "currency_exchange")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class CurrencyExchangeModel implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Id
	private int id;
	@Column(name = "exchange_from", length = 3)
	private String from;
	@Column(name = "exchange_to", length = 3)
	private String to;
	@Column(scale = 8)
	private BigDecimal exchangeValue;

}
