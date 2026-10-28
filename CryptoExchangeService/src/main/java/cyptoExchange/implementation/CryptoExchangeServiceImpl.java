package cyptoExchange.implementation;

import org.springframework.core.env.Environment;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import api.dto.CryptoExchangeDto;
import api.services.CryptoExchangeService;
import cyptoExchange.model.CryptoExchangeModel;
import cyptoExchange.repository.CryptoExchangeRepo;
import lombok.RequiredArgsConstructor;


@RestController
@RequiredArgsConstructor
public class CryptoExchangeServiceImpl implements CryptoExchangeService {
	
	private final CryptoExchangeRepo repo;
	
	private final Environment environment;

	@Override
	public ResponseEntity<?> getExchange(String from, String to) {
		CryptoExchangeModel model = repo.findByFromAndTo(from, to);
		if(model == null) {
			return ResponseEntity.status(404).body("Requested exchange pair [" + from
					+ " into " + to + "] could not be found.");
		}
		return ResponseEntity.ok(convertFromModelToDto(model));
	}
	
	public CryptoExchangeDto convertFromModelToDto (CryptoExchangeModel model) {
		CryptoExchangeDto dto = new CryptoExchangeDto(model.getFrom(), model.getTo(), model.getExchangeValue());
		dto.setInstancePort(environment.getProperty("local.server.port"));
		return dto;
	}
	
	@GetMapping("/crypto-exchange-test")
	public ResponseEntity<?> getExchangeNew(@RequestParam String from, @RequestParam String to) {
		CryptoExchangeModel model = repo.findByFromAndTo(from, to);
		if(model == null) {
			return ResponseEntity.status(404).body("Requested exchange pair [" + from
					+ " into " + to + "] could not be found.");
		}
		return ResponseEntity.ok(convertFromModelToDto(model));
	}

}
