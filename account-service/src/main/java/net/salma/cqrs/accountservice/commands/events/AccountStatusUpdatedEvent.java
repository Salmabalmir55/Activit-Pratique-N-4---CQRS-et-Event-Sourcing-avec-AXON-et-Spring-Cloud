package net.salma.cqrs.accountservice.commands.events;

import lombok.Getter;
import lombok.NoArgsConstructor;
import net.salma.cqrs.accountservice.commands.enums.AccountStatus;

@Getter
@NoArgsConstructor
public class AccountStatusUpdatedEvent extends BaseEvent<String> {
    private AccountStatus status;

    public AccountStatusUpdatedEvent(String id, AccountStatus status) {
        super(id);
        this.status = status;
    }
}
