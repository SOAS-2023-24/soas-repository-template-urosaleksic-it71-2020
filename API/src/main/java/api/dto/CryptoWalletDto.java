package api.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CryptoWalletDto {
	
	private int id;
	private String email;
	private double amountBTC;
	private double amountLTC;
	private double amountXMR;

}
