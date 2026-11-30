package net.salma.cqrs.accountservice.commands.aggregates;

import net.salma.cqrs.accountservice.commands.commands.*;
import net.salma.cqrs.accountservice.commands.enums.AccountStatus;
import net.salma.cqrs.accountservice.commands.events.*;
import net.salma.cqrs.accountservice.exceptions.AccountNotActivatedException;
import net.salma.cqrs.accountservice.exceptions.InsufficientBalanceException;
import net.salma.cqrs.accountservice.exceptions.InvalidAmountException;
import net.salma.cqrs.accountservice.exceptions.InvalidStatusChangeException;
import net.salma.cqrs.accountservice.exceptions.NegativeInitialBalanceException;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AccountAggregateTest {

    private FixtureConfiguration<AccountAggregate> fixture;

    private final AccountCreatedEvent created = new AccountCreatedEvent("acc-1", 1000, "MAD", AccountStatus.CREATED);
    private final AccountActivatedEvent activated = new AccountActivatedEvent("acc-1", AccountStatus.ACTIVATED);

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(AccountAggregate.class);
    }

    @Test
    void addAccountPublishesCreatedThenActivated() {
        fixture.givenNoPriorActivity()
                .when(new AddAccountCommand("acc-1", 1000, "MAD"))
                .expectEvents(created, activated);
    }

    @Test
    void addAccountWithNegativeBalanceIsRejected() {
        fixture.givenNoPriorActivity()
                .when(new AddAccountCommand("acc-1", -50, "MAD"))
                .expectException(NegativeInitialBalanceException.class)
                .expectNoEvents();
    }

    @Test
    void creditPublishesCreditedEvent() {
        fixture.given(created, activated)
                .when(new CreditAccountCommand("acc-1", 500, "MAD"))
                .expectEvents(new AccountCreditedEvent("acc-1", 500, "MAD"));
    }

    @Test
    void creditWithZeroAmountIsRejected() {
        fixture.given(created, activated)
                .when(new CreditAccountCommand("acc-1", 0, "MAD"))
                .expectException(InvalidAmountException.class)
                .expectNoEvents();
    }

    @Test
    void debitPublishesDebitedEventWhenBalanceIsEnough() {
        fixture.given(created, activated)
                .when(new DebitAccountCommand("acc-1", 300, "MAD"))
                .expectEvents(new AccountDebitedEvent("acc-1", 300, "MAD"));
    }

    @Test
    void debitIsRejectedWhenBalanceIsInsufficient() {
        fixture.given(created, activated)
                .when(new DebitAccountCommand("acc-1", 5000, "MAD"))
                .expectException(InsufficientBalanceException.class)
                .expectNoEvents();
    }

    @Test
    void balanceIsRebuiltFromPastEvents() {
        fixture.given(created, activated,
                        new AccountCreditedEvent("acc-1", 500, "MAD"),
                        new AccountDebitedEvent("acc-1", 1200, "MAD"))
                .when(new DebitAccountCommand("acc-1", 400, "MAD"))
                .expectException(InsufficientBalanceException.class);
    }

    @Test
    void suspendedAccountCannotBeCredited() {
        fixture.given(created, activated, new AccountStatusUpdatedEvent("acc-1", AccountStatus.SUSPENDED))
                .when(new CreditAccountCommand("acc-1", 100, "MAD"))
                .expectException(AccountNotActivatedException.class)
                .expectNoEvents();
    }

    @Test
    void suspendedAccountCannotBeDebited() {
        fixture.given(created, activated, new AccountStatusUpdatedEvent("acc-1", AccountStatus.SUSPENDED))
                .when(new DebitAccountCommand("acc-1", 100, "MAD"))
                .expectException(AccountNotActivatedException.class)
                .expectNoEvents();
    }

    @Test
    void statusUpdatePublishesStatusUpdatedEvent() {
        fixture.given(created, activated)
                .when(new UpdateAccountStatusCommand("acc-1", AccountStatus.SUSPENDED))
                .expectEvents(new AccountStatusUpdatedEvent("acc-1", AccountStatus.SUSPENDED));
    }

    @Test
    void sameStatusIsRejected() {
        fixture.given(created, activated)
                .when(new UpdateAccountStatusCommand("acc-1", AccountStatus.ACTIVATED))
                .expectException(InvalidStatusChangeException.class)
                .expectNoEvents();
    }
}
