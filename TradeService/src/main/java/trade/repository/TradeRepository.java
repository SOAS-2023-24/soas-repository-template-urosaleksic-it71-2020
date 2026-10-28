package trade.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import trade.model.TradeModel;

public interface TradeRepository extends JpaRepository<TradeModel, Integer> {
	
	TradeModel findByFromAndTo(String from, String to);

}
