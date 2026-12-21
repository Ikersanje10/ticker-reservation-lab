package io.github.ikersanje10.reservationslab.domain.exception;

public class IdempotencyConflictException extends RuntimeException {

    public IdempotencyConflictException() {
        super("Idempotency-Key already used with different reservation data");
    }
}
