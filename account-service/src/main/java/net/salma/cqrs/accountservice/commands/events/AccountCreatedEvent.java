package net.salma.cqrs.accountservice.commands.events;

import lombok.Getter;
import lombok.NoArgsConstructor;
import net.salma.cqrs.accountservice.commands.enums.AccountStatus;

@Getter
@NoArgsConstructor
public class AccountCreatedEvent extends BaseEvent<String> {
    private double initialBalance;
    private String currency;
    private AccountStatus status;

    public AccountCreatedEvent(String id, double initialBalance, String currency, AccountStatus status) {
        super(id);
        this.initialBalance = initialBalance;
        this.currency = currency;
        this.status = status;
    }
}
