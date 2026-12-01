package net.salma.cqrs.accountservice.query.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import net.salma.cqrs.accountservice.commands.enums.AccountStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Account {
    @Id
    private String id;
    private double balance;
    @Enumerated(EnumType.STRING)
    private AccountStatus status;
    private String currency;
    private Instant createdAt;
    @OneToMany(mappedBy = "account")
    @JsonIgnore
    private List<AccountOperation> operations;
}
