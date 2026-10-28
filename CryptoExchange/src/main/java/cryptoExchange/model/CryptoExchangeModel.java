package cryptoExchange.model;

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
@Table(name = "crypto_exchange")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class CryptoExchangeModel {

	@Id
	private int id;
	@Column(name = "exchange_from", length = 3)
	private String from;
	@Column(name = "exchange_to", length = 3)
	private String to;
	@Column(name = "exchange_value", scale = 8)
	private BigDecimal exchangeValue;
}
