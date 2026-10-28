package api.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TradeCryptoWalletDto {

	private double LTC;
	private double BTC;
	private double XMR;
	private String response;
}
