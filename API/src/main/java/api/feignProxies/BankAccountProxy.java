package api.feignProxies;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import api.dto.BankAccountDto;
import api.dto.CreateBankAccountDto;

@FeignClient("bank-account-service")
public interface BankAccountProxy {
	
	@PostMapping("/bank-account")
	ResponseEntity<?> createAccount(@RequestBody CreateBankAccountDto dto);
	
	@DeleteMapping("/bank-account")
	ResponseEntity<?> deleteAccount(@RequestParam("email") String email);
	
	@GetMapping("/bank-account/email")
	ResponseEntity<BankAccountDto> getAccount(@RequestParam("email") String email);
	
	@PutMapping("/bank-account")
	ResponseEntity<?> updateAccount(@RequestBody BankAccountDto dto);

}
