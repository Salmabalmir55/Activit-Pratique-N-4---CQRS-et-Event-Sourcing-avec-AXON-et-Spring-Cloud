package net.salma.cqrs.accountservice.commands.dto;

import lombok.Data;

@Data
public class AddAccountRequestDTO {
    private double initialBalance;
    private String currency;
}
