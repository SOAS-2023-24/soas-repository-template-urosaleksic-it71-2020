package cyptoConversion;

import java.math.BigDecimal;
import java.util.Base64;

import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import api.dto.CryptoConversionDto;
import api.dto.CryptoExchangeDto;
import api.dto.CryptoWalletDto;
import api.feignProxies.CryptoExchangeProxy;
import api.feignProxies.CryptoWalletProxy;
import api.services.CryptoConversionService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import util.exceptions.NoDataFoundException;


@RestController
@RequiredArgsConstructor
@Slf4j
public class CryptoConversionServiceImpl implements CryptoConversionService {

	private final CryptoExchangeProxy cryptoExchangeProxy;
	
	private final CryptoWalletProxy cryptoWalletProxy;
	
	private final ModelMapper mapper;
	
	
	@Override
	public ResponseEntity<?> getConversion(String from, String to, BigDecimal quantity, HttpServletRequest request) {
		
		
		String authHeader = request.getHeader("Authorization");
		if (authHeader == null || authHeader.isEmpty()) {
			  throw new NoDataFoundException("You are no logged in");
		}
		
		String base64UserNameAndPassword = authHeader.split(" ")[1];
		byte[] decodedBytes = Base64.getDecoder().decode(base64UserNameAndPassword);
		String decodedString = new String(decodedBytes);
		String email = decodedString.split(":")[0];
		ResponseEntity<CryptoWalletDto> cryptoWalletServiceResponse = cryptoWalletProxy.getWallet(email);
		if (! cryptoWalletServiceResponse.getStatusCode().is2xxSuccessful()) {
			log.error("Response status is not 200 ok. Get wallet method");
			throw new NoDataFoundException();
		}
	
		CryptoWalletDto cryptoWallet = cryptoWalletServiceResponse.getBody();
		log.info(" " + cryptoWallet.getAmountBTC());
		double availableAmount = 0;
		if (from.equals("BTC")) {
			availableAmount = cryptoWallet.getAmountBTC();
		} else if (from.equals("LTC")) {
			availableAmount = cryptoWallet.getAmountLTC();
		} else if (from.equals("XMR")) {
			availableAmount = cryptoWallet.getAmountXMR();
		} else {
			throw new NoDataFoundException("Type of value doesn't exist");
		}
		
		if (availableAmount < quantity.doubleValue()) {
			throw new NoDataFoundException("Not enough money in the wallet");
		}
		
		ResponseEntity<CryptoExchangeDto> cryptoExchangeServiceResponse = cryptoExchangeProxy.getExchange(from, to);
		if (! cryptoExchangeServiceResponse.getStatusCode().is2xxSuccessful()) {
			throw new NoDataFoundException();
		}
		
		CryptoExchangeDto cryptoExchange = cryptoExchangeServiceResponse.getBody();
		
		double newAmount = quantity.doubleValue() * 
				cryptoExchange.getExchangeValue().doubleValue();
		
		if (from.equals("BTC")) {
			cryptoWallet.setAmountBTC(cryptoWallet.getAmountBTC() - quantity.doubleValue());
		} else if (from.equals("LTC")) {
			cryptoWallet.setAmountLTC(cryptoWallet.getAmountLTC() - quantity.doubleValue());
		} else if (from.equals("XMR")) {
			cryptoWallet.setAmountXMR(cryptoWallet.getAmountXMR() - quantity.doubleValue());
		}
		
		if (to.equals("BTC")) {
			cryptoWallet.setAmountBTC(cryptoWallet.getAmountBTC() + newAmount);
		} else if (to.equals("LTC")) {
			cryptoWallet.setAmountLTC(cryptoWallet.getAmountLTC() + newAmount);
		} else if (to.equals("XMR")) {
			cryptoWallet.setAmountXMR(cryptoWallet.getAmountXMR() + newAmount);
		}
		
		
		CryptoWalletDto updateCryptoWalletDto = mapper.map(cryptoWallet, CryptoWalletDto.class);
		
		ResponseEntity<?> updateWalletResponse = cryptoWalletProxy.updateWalet(updateCryptoWalletDto);
		if (! updateWalletResponse.getStatusCode().is2xxSuccessful()) {
			return updateWalletResponse;
		}
		
		CryptoConversionDto conversionResultDto = new CryptoConversionDto(cryptoWallet.getAmountLTC(),
				cryptoWallet.getAmountBTC(), cryptoWallet.getAmountXMR(), 
				"Uspešno je izvršena razmena " + from + ": " + quantity + " za " + to + ": " + newAmount);
		
		return ResponseEntity.ok(conversionResultDto);
	}

}
