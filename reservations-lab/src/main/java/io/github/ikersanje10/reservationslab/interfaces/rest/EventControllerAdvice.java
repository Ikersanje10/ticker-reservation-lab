package io.github.ikersanje10.reservationslab.interfaces.rest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import io.github.ikersanje10.reservationslab.domain.exception.EventAlreadyExistException;
import io.github.ikersanje10.reservationslab.domain.exception.EventNotFoundException;
import io.github.ikersanje10.reservationslab.domain.exception.IdempotencyConflictException;
import io.github.ikersanje10.reservationslab.domain.exception.NotEnoughCapacityException;

@RestControllerAdvice
public class EventControllerAdvice {

    @ExceptionHandler(EventNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleNotFound(EventNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage()));
    }

    @ExceptionHandler(EventAlreadyExistException.class)
    public ResponseEntity<ProblemDetail> handleAlreadyExist(EventAlreadyExistException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage()));
    }

    @ExceptionHandler({NotEnoughCapacityException.class, IdempotencyConflictException.class})
    public ResponseEntity<ProblemDetail> handleConflict(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage()));
    }
}
