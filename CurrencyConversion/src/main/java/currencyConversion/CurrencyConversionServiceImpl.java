package currencyConversion;

import java.math.BigDecimal;
import java.util.Base64;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import api.dto.BankAccountDto;
import api.dto.CurrencyConversionDto;
import api.dto.CurrencyExchangeDto;
import api.feignProxies.BankAccountProxy;
import api.feignProxies.CurrencyExchangeProxy;
import api.services.CurrencyConversionService;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryRegistry;
import jakarta.servlet.http.HttpServletRequest;
import util.exceptions.NoDataFoundException;

@RestController
public class CurrencyConversionServiceImpl implements CurrencyConversionService {

	@Autowired
	private CurrencyExchangeProxy proxy;
	
	@Autowired
	private BankAccountProxy accountProxy;
	
	@Autowired 
	private ModelMapper mapper;
	
	Retry retry;
	
	public CurrencyConversionServiceImpl(RetryRegistry registry) {
		this.retry = registry.retry("default");
	}
	
	
	@Override
	@CircuitBreaker(name = "cb", fallbackMethod = "fallback")
	public ResponseEntity<?> getConversion(String from, String to, BigDecimal quantity, HttpServletRequest request) {
		
		String authHeader = request.getHeader("Authorization");
		if (authHeader == null || authHeader.isEmpty()) {
			  throw new NoDataFoundException("You are no logged in");
		}
		
		String base64UserNameAndPassword = authHeader.split(" ")[1];
		byte[] decodedBytes = Base64.getDecoder().decode(base64UserNameAndPassword);
		String decodedString = new String(decodedBytes);
		String email = decodedString.split(":")[0];
		
		ResponseEntity<BankAccountDto> bankAccountServiceResponse = accountProxy.getAccount(email);
		if (! bankAccountServiceResponse.getStatusCode().is2xxSuccessful()) {
			throw new NoDataFoundException();
		}
	
		BankAccountDto bankAccount = bankAccountServiceResponse.getBody();
		double availableAmount = 0;
		if (from.equals("RSD")) {
			availableAmount = bankAccount.getAmountRsd();
		} else if (from.equals("EUR")) {
			availableAmount = bankAccount.getAmountEur();
		} else if (from.equals("USD")) {
			availableAmount = bankAccount.getAmountUsd();
		} else if (from.equals("CHF")) {
			availableAmount = bankAccount.getAmountChf();
		} else if (from.equals("GBP")) {
			availableAmount = bankAccount.getAmountGbp();
		} else {
			throw new NoDataFoundException();
		}
		
		if (availableAmount < quantity.doubleValue()) {
			throw new NoDataFoundException("Not enough money");
		}
		
		ResponseEntity<CurrencyExchangeDto> currencyExchangeServiceResponse = proxy.getExchange(from, to);
		if (! currencyExchangeServiceResponse.getStatusCode().is2xxSuccessful()) {
			throw new NoDataFoundException();
		}
		
		CurrencyExchangeDto currencyExchange = currencyExchangeServiceResponse.getBody();
		
		double newAmount = quantity.doubleValue() * 
				currencyExchange.getExchangeValue().doubleValue();
		
		if (from.equals("RSD")) {
			bankAccount.setAmountRsd(bankAccount.getAmountRsd() - quantity.doubleValue());
		} else if (from.equals("EUR")) {
			bankAccount.setAmountEur(bankAccount.getAmountEur() - quantity.doubleValue());
		} else if (from.equals("USD")) {
			bankAccount.setAmountUsd(bankAccount.getAmountUsd() - quantity.doubleValue());
		} else if (from.equals("CHF")) {
			bankAccount.setAmountChf(bankAccount.getAmountChf() - quantity.doubleValue());
		} else if (from.equals("GBP")) {
			bankAccount.setAmountGbp(bankAccount.getAmountGbp() - quantity.doubleValue());
		}
		
		if (to.equals("RSD")) {
			bankAccount.setAmountRsd(bankAccount.getAmountRsd() + newAmount);
		} else if (to.equals("EUR")) {
			bankAccount.setAmountEur(bankAccount.getAmountEur() + newAmount);
		} else if (to.equals("USD")) {
			bankAccount.setAmountUsd(bankAccount.getAmountUsd() + newAmount);
		} else if (to.equals("CHF")) {
			bankAccount.setAmountChf(bankAccount.getAmountChf() + newAmount);
		} else if (to.equals("GBP")) {
			bankAccount.setAmountGbp(bankAccount.getAmountGbp() + newAmount);
		}
		
		BankAccountDto updateBankAcountDto = mapper.map(bankAccount, BankAccountDto.class);
		
		ResponseEntity<?> updateAccountResponse = accountProxy.updateAccount(updateBankAcountDto);
		if (! updateAccountResponse.getStatusCode().is2xxSuccessful()) {
			return updateAccountResponse;
		}
		

		CurrencyConversionDto responseDto = new CurrencyConversionDto(
				bankAccount.getAmountRsd(),
				bankAccount.getAmountEur(),
				bankAccount.getAmountUsd(),
				bankAccount.getAmountGbp(),
				bankAccount.getAmountChf(),
    "Uspešno je izvršena razmena " + from + ": " + quantity
        + " za " + to + ": " + newAmount
				);

		
		return ResponseEntity.ok(responseDto);
	}
	
	public ResponseEntity<?> fallback(CallNotPermittedException ex){
		return ResponseEntity.status(503).body(ex.getMessage());
	}
		

}
