package net.salma.cqrs.accountservice.query.repositories;

import net.salma.cqrs.accountservice.query.entities.AccountOperation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AccountOperationRepository extends JpaRepository<AccountOperation, Long> {

    List<AccountOperation> findByAccountId(String accountId);
}
