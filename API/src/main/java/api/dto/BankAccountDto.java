package api.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BankAccountDto {

	private int id;
	private String email;
	private double amountEur;
	private double amountRsd;
	private double amountUsd;
	private double amountChf;
	private double amountGbp;
}
