package net.salma.cqrs.accountservice.commands.commands;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class AddAccountCommand extends BaseCommand<String> {
    private double initialBalance;
    private String currency;

    public AddAccountCommand(String id, double initialBalance, String currency) {
        super(id);
        this.initialBalance = initialBalance;
        this.currency = currency;
    }
}
