package cryptoExchange.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import cryptoExchange.model.CryptoExchangeModel;

public interface CryptoExchangeRepo extends JpaRepository<CryptoExchangeModel, Integer> {
	
	CryptoExchangeModel findByFromAndTo(String from, String to);

}
