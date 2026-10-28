package cyptoExchange;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = {"util.exceptions", "cryptoExchange"})
public class CryptoExchangeServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(CryptoExchangeServiceApplication.class, args);
	}

}
