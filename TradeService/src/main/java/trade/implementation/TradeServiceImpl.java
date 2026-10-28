package trade.implementation;

import java.math.BigDecimal;
import java.util.Base64;

import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import api.dto.BankAccountDto;
import api.dto.CryptoWalletDto;
import api.dto.CurrencyExchangeDto;
import api.dto.TradeBankAccountDto;
import api.dto.TradeCryptoWalletDto;
import api.feignProxies.BankAccountProxy;
import api.feignProxies.CryptoWalletProxy;
import api.feignProxies.CurrencyExchangeProxy;
import api.services.TradeService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import trade.model.TradeModel;
import trade.repository.TradeRepository;
import util.exceptions.NoDataFoundException;


@RestController
@RequiredArgsConstructor
public class TradeServiceImpl implements TradeService {

	private final TradeRepository repo;
	
	private final CurrencyExchangeProxy currencyExchangeProxy;
	
	private final BankAccountProxy bankAccountProxy;
	
	private final CryptoWalletProxy cryptoWalletProxy;
	
	private final ModelMapper mapper;
	
	@Override
	public ResponseEntity<?> getExchange(String from, String to, BigDecimal quantity, HttpServletRequest request) {
		
		String authHeader = request.getHeader("Authorization");
		if (authHeader == null || authHeader.isEmpty()) {
			  throw new NoDataFoundException("You are not logged in");
		}
		
		String base64UserNameAndPassword = authHeader.split(" ")[1];
		byte[] decodedBytes = Base64.getDecoder().decode(base64UserNameAndPassword);
		String decodedString = new String(decodedBytes);
		String email = decodedString.split(":")[0];
		
		if(from.equals("RSD") || from.equals("CHF") || from.equals("GBP") || from.equals("EUR") || from.equals("USD"))
		{
			ResponseEntity<BankAccountDto> bankAccountServiceResponse = bankAccountProxy.getAccount(email);
			if (! bankAccountServiceResponse.getStatusCode().is2xxSuccessful()) {
				throw new NoDataFoundException();
			}
			
			String fromOriginal = from;
			double amountToExchange = quantity.doubleValue();
		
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
			
			if (!to.equals("BTC") && !to.equals("LTC") && !to.equals("XMR")) {
			    throw new NoDataFoundException("The entered currency is not valid.");
			}
			
			if (availableAmount < quantity.doubleValue()) {
				throw new NoDataFoundException("Not enough money");
			}
			
			if (from.equals("RSD") || from.equals("CHF") || from.equals("GBP")) {
				String wantedCurrency = "EUR";
				ResponseEntity<CurrencyExchangeDto> currencyExchangeResponse = currencyExchangeProxy.getExchange(from, wantedCurrency);
				if (! currencyExchangeResponse.getStatusCode().is2xxSuccessful()) {
					throw new NoDataFoundException();
				}
				
				amountToExchange = amountToExchange * currencyExchangeResponse.getBody().getExchangeValue().doubleValue();
				from = wantedCurrency;
			}
			
			TradeModel tradeModel = repo.findByFromAndTo(from, to);
			
			double quantityInCrypto = amountToExchange * tradeModel.getExchangeValue().doubleValue();
			
			ResponseEntity<CryptoWalletDto> cryptoWalletServiceResponse = cryptoWalletProxy.getWallet(email);
			if (! cryptoWalletServiceResponse.getStatusCode().is2xxSuccessful()) {
				throw new NoDataFoundException();
			}
		
			CryptoWalletDto cryptoWallet = cryptoWalletServiceResponse.getBody();
			if (to.equals("BTC")) {
				cryptoWallet.setAmountBTC(cryptoWallet.getAmountBTC() + quantityInCrypto);
			} else if (to.equals("LTC")) {
				cryptoWallet.setAmountLTC(cryptoWallet.getAmountLTC() + quantityInCrypto);
			} else if (to.equals("XMR")) {
				cryptoWallet.setAmountXMR(cryptoWallet.getAmountXMR() + quantityInCrypto);
			} else {
				throw new NoDataFoundException();
			}
			
			if (fromOriginal.equals("RSD")) {
				bankAccount.setAmountRsd(bankAccount.getAmountRsd() - quantity.doubleValue());
			} else if (fromOriginal.equals("EUR")) {
				bankAccount.setAmountEur(bankAccount.getAmountEur() - quantity.doubleValue());
			} else if (fromOriginal.equals("USD")) {
				bankAccount.setAmountUsd(bankAccount.getAmountUsd() - quantity.doubleValue());
			} else if (fromOriginal.equals("CHF")) {
				bankAccount.setAmountChf(bankAccount.getAmountChf() - quantity.doubleValue());
			} else if (fromOriginal.equals("GBP")) {
				bankAccount.setAmountGbp(bankAccount.getAmountGbp() - quantity.doubleValue());
			} else {
				throw new NoDataFoundException();
			}
			
			
			BankAccountDto updateAccountDto = mapper.map(bankAccount, BankAccountDto.class);
			
			ResponseEntity<?> updateAccountResponse = bankAccountProxy.updateAccount(updateAccountDto);
			if (! updateAccountResponse.getStatusCode().is2xxSuccessful()) {
				return updateAccountResponse;
			}
			
			CryptoWalletDto updateWalletDto = mapper.map(cryptoWallet, CryptoWalletDto.class);
			
			ResponseEntity<?> updateWalletResponse = cryptoWalletProxy.updateWalet(updateWalletDto);
			if (! updateWalletResponse.getStatusCode().is2xxSuccessful()) {
				return updateWalletResponse;
			}
			
			TradeCryptoWalletDto responseDto = new TradeCryptoWalletDto(cryptoWallet.getAmountLTC(), 
					cryptoWallet.getAmountBTC(), cryptoWallet.getAmountXMR()
					,"Uspešno je izvršena razmena " + from + ": " + quantity + " za " + to + ": " + quantityInCrypto
					+ ". " + " Stanje crypto novčanika: " 	);
			
			return ResponseEntity.ok(responseDto);
		} else if (from.equals("BTC") || from.equals("LTC") || from.equals("XMR")) {
			double quantityToChange = quantity.doubleValue();
			double quantityInFiat;
			
			ResponseEntity<CryptoWalletDto> cryptoWalletServiceResponse = cryptoWalletProxy.getWallet(email);
			if (! cryptoWalletServiceResponse.getStatusCode().is2xxSuccessful()) {
				throw new NoDataFoundException();
			}
			
			CryptoWalletDto cryptoWallet = cryptoWalletServiceResponse.getBody();
			double availableAmount = 0;
			if (from.equals("BTC")) {
				availableAmount = cryptoWallet.getAmountBTC();
			} else if (from.equals("LTC")) {
				availableAmount = cryptoWallet.getAmountLTC();
			} else if (from.equals("XMR")) {
				availableAmount = cryptoWallet.getAmountXMR();
			} else {
				throw new NoDataFoundException();
			}
			
			if(!to.equals("RSD") && !to.equals("CHF") && !to.equals("GBP") && !to.equals("EUR") && !to.equals("USD")) {
				throw new NoDataFoundException("The entered currency is not valid.");
			}
			
			if (availableAmount < quantity.doubleValue()) {
				throw new NoDataFoundException("Not enough money");
			}
			
			if (to.equals("RSD") || to.equals("CHF") || to.equals("GBP")) {
				String prefferedCurrency = "EUR";
				
				TradeModel tradeModel = repo.findByFromAndTo(from, prefferedCurrency);
				double quantityInEUR = quantityToChange * tradeModel.getExchangeValue().doubleValue();
				
				ResponseEntity<CurrencyExchangeDto> currencyExchangeResponse = currencyExchangeProxy.getExchange(prefferedCurrency, to);
				if (! currencyExchangeResponse.getStatusCode().is2xxSuccessful()) {
					throw new NoDataFoundException();
				}
				
				quantityInFiat = quantityInEUR * currencyExchangeResponse.getBody().getExchangeValue().doubleValue();
			} else {
				TradeModel tradeModel = repo.findByFromAndTo(from, to);
				quantityInFiat = quantityToChange * tradeModel.getExchangeValue().doubleValue();
			}
			
			if (from.equals("BTC")) {
				cryptoWallet.setAmountBTC(cryptoWallet.getAmountBTC() - quantity.doubleValue());
			} else if (from.equals("LTC")) {
				cryptoWallet.setAmountLTC(cryptoWallet.getAmountLTC() - quantity.doubleValue());
			} else if (from.equals("XMR")) {
				cryptoWallet.setAmountXMR(cryptoWallet.getAmountXMR() - quantity.doubleValue());
			} else {
				throw new NoDataFoundException();
			}
			
			ResponseEntity<BankAccountDto> bankAccountServiceResponse = bankAccountProxy.getAccount(email);
			if (! bankAccountServiceResponse.getStatusCode().is2xxSuccessful()) {
				throw new NoDataFoundException();
			}
		
			BankAccountDto bankAccount = bankAccountServiceResponse.getBody();
			if (to.equals("RSD")) {
				bankAccount.setAmountRsd(bankAccount.getAmountRsd() + quantityInFiat);
			} else if (to.equals("EUR")) {
				bankAccount.setAmountEur(bankAccount.getAmountEur() + quantityInFiat);
			} else if (to.equals("USD")) {
				bankAccount.setAmountUsd(bankAccount.getAmountUsd() + quantityInFiat);
			} else if (to.equals("CHF")) {
				bankAccount.setAmountChf(bankAccount.getAmountChf() + quantityInFiat);
			} else if (to.equals("GBP")) {
				bankAccount.setAmountGbp(bankAccount.getAmountGbp() + quantityInFiat);
			} else {
				throw new NoDataFoundException();
			}
			
			
			BankAccountDto updateAccountDto = mapper.map(bankAccount, BankAccountDto.class);
			
			ResponseEntity<?> updateAccountResponse = bankAccountProxy.updateAccount(updateAccountDto);
			if (! updateAccountResponse.getStatusCode().is2xxSuccessful()) {
				return updateAccountResponse;
			}
			
			CryptoWalletDto updateWalletDto = mapper.map(cryptoWallet, CryptoWalletDto.class);
			
			ResponseEntity<?> updateWalletResponse = cryptoWalletProxy.updateWalet(updateWalletDto);
			if (! updateWalletResponse.getStatusCode().is2xxSuccessful()) {
				return updateWalletResponse;
			}
			
			TradeBankAccountDto responseDto = new TradeBankAccountDto();
			responseDto.setMessage("Uspešno je izvršena razmena " + from + ": " + quantity + " za " + to + ": " + quantityInFiat
					+ ". " + " Stanje bankovnog računa: " );	
			responseDto.setAmountRsd(bankAccount.getAmountRsd());
			responseDto.setAmountEur(bankAccount.getAmountEur());
			responseDto.setAmountUsd(bankAccount.getAmountUsd());
			responseDto.setAmountChf(bankAccount.getAmountChf());
			responseDto.setAmountGbp(bankAccount.getAmountGbp());
		
			
			return ResponseEntity.ok(responseDto);
			
		} else {
			throw new NoDataFoundException("The entered currency is not valid.");
		}
	}

}
