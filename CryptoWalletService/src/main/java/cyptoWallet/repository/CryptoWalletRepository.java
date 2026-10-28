package cyptoWallet.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import cyptoWallet.model.CryptoWallet;

public interface CryptoWalletRepository extends JpaRepository<CryptoWallet, Integer> {
	

	Optional<CryptoWallet> findByEmail(String email);
}
