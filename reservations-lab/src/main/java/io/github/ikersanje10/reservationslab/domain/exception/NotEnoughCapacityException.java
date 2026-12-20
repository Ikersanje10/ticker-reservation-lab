package io.github.ikersanje10.reservationslab.domain.exception;

public class NotEnoughCapacityException extends RuntimeException {

    public NotEnoughCapacityException(Long id) {
        super("There are not enough space left in the event: " + id);
    }
}
