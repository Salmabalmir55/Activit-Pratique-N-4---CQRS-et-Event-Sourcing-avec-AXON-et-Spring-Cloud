package net.salma.cqrs.accountservice.commands.aggregates;

import net.salma.cqrs.accountservice.commands.commands.*;
import net.salma.cqrs.accountservice.commands.enums.AccountStatus;
import net.salma.cqrs.accountservice.commands.events.*;
import net.salma.cqrs.accountservice.exceptions.AccountNotActivatedException;
import net.salma.cqrs.accountservice.exceptions.InsufficientBalanceException;
import net.salma.cqrs.accountservice.exceptions.InvalidAmountException;
import net.salma.cqrs.accountservice.exceptions.InvalidStatusChangeException;
import net.salma.cqrs.accountservice.exceptions.NegativeInitialBalanceException;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

/** Fonction de décision (@CommandHandler) et fonction d'évolution (@EventSourcingHandler). */
@Aggregate
public class AccountAggregate {

    @AggregateIdentifier
    private String accountId;
    private double balance;
    private String currency;
    private AccountStatus status;

    public AccountAggregate() {
        // requis par Axon pour reconstruire l'agrégat à partir des événements
    }

    @CommandHandler
    public AccountAggregate(AddAccountCommand command) {
        if (command.getInitialBalance() < 0) {
            throw new NegativeInitialBalanceException(
                    "Le solde initial ne peut pas être négatif : " + command.getInitialBalance());
        }
        AggregateLifecycle.apply(new AccountCreatedEvent(
                command.getId(), command.getInitialBalance(), command.getCurrency(), AccountStatus.CREATED));
        AggregateLifecycle.apply(new AccountActivatedEvent(command.getId(), AccountStatus.ACTIVATED));
    }

    @EventSourcingHandler
    public void on(AccountCreatedEvent event) {
        this.accountId = event.getId();
        this.balance = event.getInitialBalance();
        this.currency = event.getCurrency();
        this.status = event.getStatus();
    }

    @EventSourcingHandler
    public void on(AccountActivatedEvent event) {
        this.status = event.getStatus();
    }

    @CommandHandler
    public void handle(CreditAccountCommand command) {
        checkAmount(command.getAmount());
        checkActivated();
        AggregateLifecycle.apply(new AccountCreditedEvent(command.getId(), command.getAmount(), command.getCurrency()));
    }

    @EventSourcingHandler
    public void on(AccountCreditedEvent event) {
        this.balance += event.getAmount();
    }

    @CommandHandler
    public void handle(DebitAccountCommand command) {
        checkAmount(command.getAmount());
        checkActivated();
        if (this.balance < command.getAmount()) {
            throw new InsufficientBalanceException(
                    "Solde insuffisant : " + this.balance + " < " + command.getAmount());
        }
        AggregateLifecycle.apply(new AccountDebitedEvent(command.getId(), command.getAmount(), command.getCurrency()));
    }

    @EventSourcingHandler
    public void on(AccountDebitedEvent event) {
        this.balance -= event.getAmount();
    }

    private void checkActivated() {
        if (this.status != AccountStatus.ACTIVATED) {
            throw new AccountNotActivatedException("Le compte n'est pas activé : " + this.status);
        }
    }

    private void checkAmount(double amount) {
        if (amount <= 0) {
            throw new InvalidAmountException("Le montant doit être strictement positif : " + amount);
        }
    }

    @CommandHandler
    public void handle(UpdateAccountStatusCommand command) {
        if (command.getStatus() == this.status) {
            throw new InvalidStatusChangeException("Le compte a déjà le statut " + this.status);
        }
        AggregateLifecycle.apply(new AccountStatusUpdatedEvent(command.getId(), command.getStatus()));
    }

    @EventSourcingHandler
    public void on(AccountStatusUpdatedEvent event) {
        this.status = event.getStatus();
    }
}
