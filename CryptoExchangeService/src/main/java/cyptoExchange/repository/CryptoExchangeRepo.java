package cyptoExchange.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import cyptoExchange.model.CryptoExchangeModel;

public interface CryptoExchangeRepo extends JpaRepository<CryptoExchangeModel, Integer> {
	
	CryptoExchangeModel findByFromAndTo(String from, String to);

}
