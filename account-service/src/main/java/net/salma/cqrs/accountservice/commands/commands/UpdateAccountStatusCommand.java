package net.salma.cqrs.accountservice.commands.commands;

import lombok.Getter;
import lombok.NoArgsConstructor;
import net.salma.cqrs.accountservice.commands.enums.AccountStatus;

@Getter
@NoArgsConstructor
public class UpdateAccountStatusCommand extends BaseCommand<String> {
    private AccountStatus status;

    public UpdateAccountStatusCommand(String id, AccountStatus status) {
        super(id);
        this.status = status;
    }
}
