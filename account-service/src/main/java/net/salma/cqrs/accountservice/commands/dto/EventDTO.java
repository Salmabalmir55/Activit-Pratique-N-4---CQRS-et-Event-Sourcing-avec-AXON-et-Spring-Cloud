package net.salma.cqrs.accountservice.commands.dto;

import java.time.Instant;

public record EventDTO(String type, long sequenceNumber, Instant timestamp, Object payload) {
}
