package bankAccount.implementation;

import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import api.dto.BankAccountDto;
import api.dto.CreateBankAccountDto;
import api.services.BankAccountService;
import bankAccount.model.BankAccount;
import bankAccount.repository.BankAccountRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import util.exceptions.EntityFoundException;
import util.exceptions.NoDataFoundException;


@RestController
@RequiredArgsConstructor
@Slf4j
public class BankAccountServiceImpl implements BankAccountService {

	
	private final BankAccountRepository repo;
	
	private final ModelMapper mapper;
	
	
	@Override
	public List<BankAccountDto> getBankAccounts() {
		
		List<BankAccount> bankAccountModels = repo.findAll();
		List<BankAccountDto> bankAccountDto = bankAccountModels.stream()
				.map(account -> mapper.map(account, BankAccountDto.class))
				.collect(Collectors.toList());
		
		log.info("Found and returned list of accounts");
		return bankAccountDto;
	}

	@Override
	public ResponseEntity<?> GetAccountById(int id) {
		
		Optional<BankAccount> bankAccount = repo.findById(id);
		if (bankAccount.isEmpty()) {
			log.error("Account doesn't exist");
			throw new NoDataFoundException("Account doesn't exist");
		}
		
		log.info("Found and returned the account");
		
		return ResponseEntity.ok(mapper.map(bankAccount, BankAccountDto.class));
	}

	@Override
	public ResponseEntity<?> GetAccountByEmail(String email) {
		
		Optional<BankAccount> bankAccount = repo.findByEmail(email);
		if (!bankAccount.isPresent()) {
			log.error("Account doesn't exist");
			throw new NoDataFoundException("Account doesn't exist");
		}
		
		log.info("Found and returned the account");
		return ResponseEntity.ok(mapper.map(bankAccount, BankAccountDto.class));
	}

	@Override
	public ResponseEntity<?> CreateAccount(CreateBankAccountDto dto) {
		
		if(!repo.findByEmail(dto.getEmail()).isEmpty()) {
			log.error("Account already exist");
			throw new EntityFoundException("Account with the selected email already exists");
		}
		
		BankAccount model = mapper.map(dto, BankAccount.class);
		log.info("Created a new account");
		return ResponseEntity.status(201).body(repo.save(model));
	}

	@Override
	public ResponseEntity<?> UpdateAccount(BankAccountDto dto) {
		
		Optional<BankAccount> bankAccount = repo.findById(dto.getId());
		if (bankAccount.isEmpty()) {
			log.error("Account doesn't exist");
			throw new NoDataFoundException("Account doesn't exist");
		}
		
		BankAccount model = bankAccount.get();
		mapper.map(dto, model);
		log.info("Found and updated the account");
		return ResponseEntity.status(200).body(repo.save(model));
	}

	@Override
	public ResponseEntity<?> DeleteAccount(String email) {
		
		Optional<BankAccount> bankAccount = repo.findByEmail(email);
		
		if (bankAccount.isEmpty()) {
			log.error("Account doesn't exist ");
			throw new NoDataFoundException("Account doesn't exist");
		}
		
		repo.deleteById(bankAccount.get().getId());
		log.info("Deleted the account");
		return ResponseEntity.status(200).body(null);
	}

	@Override
	public ResponseEntity<?> GetMyAccount(HttpServletRequest request) {
		
		String authHeader = request.getHeader("Authorization");
		if (authHeader == null || authHeader.isEmpty()) {
			  throw new NoDataFoundException("Not authorized");
		}
		
		String base64UserNameAndPassword = authHeader.split(" ")[1];
		byte[] decodedBytes = Base64.getDecoder().decode(base64UserNameAndPassword);
		String decodedString = new String(decodedBytes);
		String email = decodedString.split(":")[0];
		
		
		
		Optional<BankAccount> bankAccount = repo.findByEmail(email);
		if (bankAccount.isEmpty()) {
			log.error("Account doesn't exist");
			throw new NoDataFoundException("Account doesn't exist");
		}
		
		return ResponseEntity.ok(mapper.map(bankAccount, BankAccountDto.class));
	}

}
