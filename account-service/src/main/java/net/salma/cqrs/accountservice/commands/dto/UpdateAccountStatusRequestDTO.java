package net.salma.cqrs.accountservice.commands.dto;

import lombok.Data;
import net.salma.cqrs.accountservice.commands.enums.AccountStatus;

@Data
public class UpdateAccountStatusRequestDTO {
    private String accountId;
    private AccountStatus status;
}
