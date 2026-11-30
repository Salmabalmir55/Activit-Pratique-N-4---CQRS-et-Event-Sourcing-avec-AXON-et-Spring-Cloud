package net.salma.cqrs.accountservice.commands.controllers;

import lombok.RequiredArgsConstructor;
import net.salma.cqrs.accountservice.commands.commands.*;
import net.salma.cqrs.accountservice.commands.dto.*;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/commands/account")
@RequiredArgsConstructor
public class AccountCommandController {

    private final CommandGateway commandGateway;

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
}
