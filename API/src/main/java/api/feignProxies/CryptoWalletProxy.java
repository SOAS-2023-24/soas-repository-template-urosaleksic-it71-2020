package api.feignProxies;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import api.dto.CreateCryptoWallet;
import api.dto.CryptoWalletDto;

@FeignClient("crypto-wallet-service")
public interface CryptoWalletProxy {
	
	@GetMapping("/crypto-wallet/email")
	ResponseEntity<CryptoWalletDto> getWallet(@RequestParam("email") String email);
	
	@PostMapping("/crypto-wallet")
	ResponseEntity<?> createWallet(@RequestBody CreateCryptoWallet dto);
	
	@PutMapping("/crypto-wallet")
	ResponseEntity<?> updateWalet(@RequestBody CryptoWalletDto dto);
	
	@DeleteMapping("/crypto-wallet")
	ResponseEntity<?> deleteWallet(@RequestParam("email") String email);

}
