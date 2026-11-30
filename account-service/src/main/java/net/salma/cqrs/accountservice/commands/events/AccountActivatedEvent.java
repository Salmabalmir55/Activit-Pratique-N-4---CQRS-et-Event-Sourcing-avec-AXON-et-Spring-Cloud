package net.salma.cqrs.accountservice.commands.events;

import lombok.Getter;
import lombok.NoArgsConstructor;
import net.salma.cqrs.accountservice.commands.enums.AccountStatus;

@Getter
@NoArgsConstructor
public class AccountActivatedEvent extends BaseEvent<String> {
    private AccountStatus status;

    public AccountActivatedEvent(String id, AccountStatus status) {
        super(id);
        this.status = status;
    }
}
