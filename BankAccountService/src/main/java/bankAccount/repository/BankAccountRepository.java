package bankAccount.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import bankAccount.model.BankAccount;

public interface BankAccountRepository extends JpaRepository<BankAccount, Integer> {

	Optional<BankAccount> findByEmail(String email);
}
