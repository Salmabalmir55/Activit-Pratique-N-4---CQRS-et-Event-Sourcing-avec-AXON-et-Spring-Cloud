package net.salma.cqrs.accountservice.exceptions;

import org.axonframework.commandhandling.CommandExecutionException;
import org.axonframework.modelling.command.AggregateNotFoundException;
import org.axonframework.queryhandling.QueryExecutionException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.concurrent.CompletionException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    public record ErrorResponse(int status, String error, String message) {
    }

    @ExceptionHandler({NegativeInitialBalanceException.class, InvalidAmountException.class,
            InsufficientBalanceException.class, AccountNotActivatedException.class,
            InvalidStatusChangeException.class, AccountNotFoundException.class, AggregateNotFoundException.class,
            CommandExecutionException.class, QueryExecutionException.class, CompletionException.class})
    public ResponseEntity<ErrorResponse> handle(Exception exception) {
        Throwable cause = businessCause(exception);
        HttpStatus status = statusOf(cause);
        return ResponseEntity.status(status)
                .body(new ErrorResponse(status.value(), status.getReasonPhrase(), cause.getMessage()));
    }

    /** Axon peut envelopper l'exception métier : on remonte la chaîne pour la retrouver. */
    private Throwable businessCause(Throwable throwable) {
        for (Throwable t = throwable; t != null; t = t.getCause()) {
            if (statusOf(t) != HttpStatus.INTERNAL_SERVER_ERROR) {
                return t;
            }
        }
        return throwable;
    }

    private HttpStatus statusOf(Throwable throwable) {
        if (throwable instanceof NegativeInitialBalanceException || throwable instanceof InvalidAmountException) {
            return HttpStatus.BAD_REQUEST;
        }
        if (throwable instanceof InsufficientBalanceException || throwable instanceof AccountNotActivatedException
                || throwable instanceof InvalidStatusChangeException) {
            return HttpStatus.CONFLICT;
        }
        if (throwable instanceof AccountNotFoundException || throwable instanceof AggregateNotFoundException) {
            return HttpStatus.NOT_FOUND;
        }
        return HttpStatus.INTERNAL_SERVER_ERROR;
    }
}
