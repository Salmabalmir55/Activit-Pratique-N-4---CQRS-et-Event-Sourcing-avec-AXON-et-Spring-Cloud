package net.salma.cqrs.accountservice.commands.controllers;

import lombok.RequiredArgsConstructor;
import net.salma.cqrs.accountservice.commands.commands.*;
import net.salma.cqrs.accountservice.commands.dto.*;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.List;

@RestController
@RequestMapping("/commands/account")
@RequiredArgsConstructor
public class AccountCommandController {

    private final CommandGateway commandGateway;
    private final EventStore eventStore;

    @PostMapping("/create")
    public CompletableFuture<CommandResponseDTO> addNewAccount(@RequestBody AddAccountRequestDTO request) {
        return commandGateway.<String>send(new AddAccountCommand(
                        UUID.randomUUID().toString(), request.getInitialBalance(), request.getCurrency()))
                .thenApply(accountId -> new CommandResponseDTO(accountId, "Compte créé"));
    }

    @PutMapping("/credit")
    public CompletableFuture<CommandResponseDTO> creditAccount(@RequestBody CreditAccountRequestDTO request) {
        return commandGateway.send(new CreditAccountCommand(
                        request.getAccountId(), request.getAmount(), request.getCurrency()))
                .thenApply(result -> new CommandResponseDTO(request.getAccountId(),
                        "Compte crédité de " + request.getAmount() + " " + request.getCurrency()));
    }

    @PutMapping("/debit")
    public CompletableFuture<CommandResponseDTO> debitAccount(@RequestBody DebitAccountRequestDTO request) {
        return commandGateway.send(new DebitAccountCommand(
                        request.getAccountId(), request.getAmount(), request.getCurrency()))
                .thenApply(result -> new CommandResponseDTO(request.getAccountId(),
                        "Compte débité de " + request.getAmount() + " " + request.getCurrency()));
    }

    @PutMapping("/updateStatus")
    public CompletableFuture<CommandResponseDTO> updateStatus(@RequestBody UpdateAccountStatusRequestDTO request) {
        return commandGateway.send(new UpdateAccountStatusCommand(request.getAccountId(), request.getStatus()))
                .thenApply(result -> new CommandResponseDTO(request.getAccountId(),
                        "Statut du compte : " + request.getStatus()));
    }

    @GetMapping("/eventStore/{accountId}")
    public List<EventDTO> eventStore(@PathVariable String accountId) {
        List<EventDTO> events = eventStore.readEvents(accountId).asStream()
                .map(message -> new EventDTO(
                        message.getPayloadType().getSimpleName(),
                        message.getSequenceNumber(),
                        message.getTimestamp(),
                        message.getPayload()))
                .toList();
        if (events.isEmpty()) {
            throw new net.salma.cqrs.accountservice.exceptions.AccountNotFoundException("Aucun événement pour le compte " + accountId);
        }
        return events;
    }
}
