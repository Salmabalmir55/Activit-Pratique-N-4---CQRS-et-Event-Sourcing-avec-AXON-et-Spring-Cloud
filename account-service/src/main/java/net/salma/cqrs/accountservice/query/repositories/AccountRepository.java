package net.salma.cqrs.accountservice.query.repositories;

import net.salma.cqrs.accountservice.query.entities.Account;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<Account, String> {
}
