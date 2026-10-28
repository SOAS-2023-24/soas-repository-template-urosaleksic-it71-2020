package cyptoWallet.implementation;

import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import api.dto.CreateCryptoWallet;
import api.dto.CryptoWalletDto;
import api.services.CryptoWalletService;
import cyptoWallet.model.CryptoWallet;
import cyptoWallet.repository.CryptoWalletRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import util.exceptions.EntityFoundException;
import util.exceptions.NoDataFoundException;


@RestController
@RequiredArgsConstructor
@Slf4j
public class CryptoWalletServiceImpl implements CryptoWalletService {

	private final CryptoWalletRepository repo;
	
	private final ModelMapper mapper;
	@Override
	public List<CryptoWalletDto> getCryptoWallets() {
		List<CryptoWallet> cryptoWalletModels = repo.findAll();
		List<CryptoWalletDto> cryptoWallettDto = cryptoWalletModels.stream()
				.map(wallet -> mapper.map(wallet, CryptoWalletDto.class))
				.collect(Collectors.toList());
		
		log.info("Found and returned list of wallets");
		return cryptoWallettDto;
	}

	@Override
	public ResponseEntity<?> GetWaletById(int id) {
		
		Optional<CryptoWallet> cryptoWallet = repo.findById(id);
		if (cryptoWallet .isEmpty()) {
			log.error("Wallet doesn't exist");
			throw new NoDataFoundException("Wallet doesn't exist");
		}
		
		log.info("Found and returned the wallet");
		
		return ResponseEntity.ok(mapper.map(cryptoWallet , CryptoWalletDto.class));
	}

	@Override
	public ResponseEntity<?> GetWaletByEmail(String email) {
		Optional<CryptoWallet> cryptoWallet = repo.findByEmail(email);
		if (!cryptoWallet.isPresent()) {
			log.error("Wallet doesn't exist");
			throw new NoDataFoundException("Wallet doesn't exist");
		}
		
		log.info("Found and returned the wallet");
		return ResponseEntity.ok(mapper.map(cryptoWallet, CryptoWalletDto.class));
	}

	@Override
	public ResponseEntity<?> CreateWalet(CreateCryptoWallet dto) {
		
		if(!repo.findByEmail(dto.getEmail()).isEmpty()) {
			log.error("Wallet already exist");
			throw new EntityFoundException("Wallet with the selected email already exists");
		}
		
		CryptoWallet model = mapper.map(dto, CryptoWallet.class);
		log.info("Created a new wallet");
		return ResponseEntity.status(201).body(repo.save(model));
	}

	@Override
	public ResponseEntity<?> UpdateWalet(CryptoWalletDto dto) {
		
		Optional<CryptoWallet> cryptoWallet = repo.findById(dto.getId());
		if (cryptoWallet.isEmpty()) {
			log.error("Wallet doesn't exist");
			throw new NoDataFoundException("Wallet doesn't exist");
		}
		
		CryptoWallet model = cryptoWallet.get();
		mapper.map(dto, model);
		log.info("Found and updated the wallet");
		return ResponseEntity.status(200).body(repo.save(model));
	}

	@Override
	public ResponseEntity<?> DeleteWalet(String email) {
		
		Optional<CryptoWallet> cryptoWallet = repo.findByEmail(email);
		
		if (cryptoWallet.isEmpty()) {
			log.error("Wallet doesn't exist ");
			throw new NoDataFoundException("Wallet doesn't exist");
		}
		
		repo.deleteById(cryptoWallet.get().getId());
		log.info("Deleted the wallet");
		return ResponseEntity.status(200).body(null);
	}

	@Override
	public ResponseEntity<?> GetMyWalet(HttpServletRequest request) {
		String authHeader = request.getHeader("Authorization");
		if (authHeader == null || authHeader.isEmpty()) {
			  throw new NoDataFoundException("Not authorized");
		}
		
		String base64UserNameAndPassword = authHeader.split(" ")[1];
		byte[] decodedBytes = Base64.getDecoder().decode(base64UserNameAndPassword);
		String decodedString = new String(decodedBytes);
		String email = decodedString.split(":")[0];
		
		
		
		Optional<CryptoWallet> cryptoWallet = repo.findByEmail(email);
		if (cryptoWallet.isEmpty()) {
			log.error("Wallet doesn't exist");
			throw new NoDataFoundException("Wallet doesn't exist");
		}
		
		return ResponseEntity.ok(mapper.map(cryptoWallet, CryptoWalletDto.class));
	}

}
