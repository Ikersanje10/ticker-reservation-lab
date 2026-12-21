package io.github.ikersanje10.reservationslab.interfaces.rest;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.github.ikersanje10.reservationslab.application.dto.CreateEventCommand;
import io.github.ikersanje10.reservationslab.application.service.EventService;
import io.github.ikersanje10.reservationslab.domain.model.Event;
import io.github.ikersanje10.reservationslab.domain.model.Reservation;
import io.github.ikersanje10.reservationslab.interfaces.dto.EventRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;

@RestController
@CrossOrigin
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @GetMapping("/events")
    public ResponseEntity<List<Event>> getAllEvents() {
        return ResponseEntity.ok(eventService.getAllEvents());
    }

    @GetMapping("/events/{id}")
    public ResponseEntity<Event> getEventById(@PathVariable long id) {
        return ResponseEntity.ok(eventService.getEventById(id));
    }

    @PostMapping("/events")
    public ResponseEntity<Event> addEvent(@Valid @RequestBody EventRequest payload) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(eventService.createEvent(new CreateEventCommand(payload.name(), payload.capacity())));
    }

    @PostMapping("/events/{id}/reservations")
    public ResponseEntity<Reservation> reservateEvent(@PathVariable Long id, @RequestParam @Min(1) int seats,
            @RequestHeader("Idempotency-Key") UUID idempotencyKey) {
        return ResponseEntity.ok(eventService.reservation(id, seats, idempotencyKey));
    }
}
