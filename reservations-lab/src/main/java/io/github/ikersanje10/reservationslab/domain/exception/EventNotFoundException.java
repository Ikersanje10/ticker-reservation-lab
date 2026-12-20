package io.github.ikersanje10.reservationslab.domain.exception;

public class EventNotFoundException extends RuntimeException {

    public EventNotFoundException(Long id) {
        super("It doesn't exist an event with id " + id);
    }
}
