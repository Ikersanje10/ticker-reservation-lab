package io.github.ikersanje10.reservationslab.domain.exception;

public class EventAlreadyExistException extends RuntimeException {

    public EventAlreadyExistException(String name) {
        super("There is already one event with the name " + name);
    }
}
