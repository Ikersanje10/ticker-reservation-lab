package io.github.ikersanje10.reservationslab.application.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;

import io.github.ikersanje10.reservationslab.application.dto.CreateEventCommand;
import io.github.ikersanje10.reservationslab.domain.exception.EventAlreadyExistException;
import io.github.ikersanje10.reservationslab.domain.exception.EventNotFoundException;
import io.github.ikersanje10.reservationslab.domain.exception.IdempotencyConflictException;
import io.github.ikersanje10.reservationslab.domain.exception.NotEnoughCapacityException;
import io.github.ikersanje10.reservationslab.domain.model.Event;
import io.github.ikersanje10.reservationslab.domain.model.Reservation;
import io.github.ikersanje10.reservationslab.domain.repository.EventRespository;
import io.github.ikersanje10.reservationslab.domain.repository.ReservationsRepository;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EventService {

    private final EventRespository eventRespository;
    private final ReservationsRepository reservationsRepository;

    public EventService(EventRespository eventRespository, ReservationsRepository reservationsRepository) {
        this.eventRespository = eventRespository;
        this.reservationsRepository = reservationsRepository;
    }

    public List<Event> getAllEvents() {
        return eventRespository.getAllEvents();
    }

    public Event getEventById(Long id) {
        Event event = eventRespository.findById(id)
                .orElseThrow(() -> new EventNotFoundException(id));

        return event;
    }

    @Transactional
    public Event createEvent(CreateEventCommand payload) {
        if (eventRespository.existByName(payload.name())) {
            throw new EventAlreadyExistException(payload.name());
        }

        return eventRespository.save(new Event(payload.name(), payload.capacity()));
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Reservation reservation(Long id, int seats, UUID idempotencyKey) {
        reservationsRepository.lockIdempotencyKey(idempotencyKey);
        Optional<Reservation> alreadyExistReservation = reservationsRepository.findByIdempotencyKey(idempotencyKey);
        if (alreadyExistReservation.isPresent()) {
            Reservation existing = alreadyExistReservation.get();
            if (!id.equals(existing.getEvent_id()) || seats != existing.getSeats()) {
                throw new IdempotencyConflictException();
            }
            return existing;
        }

        int updated = eventRespository.updateEventCapacity(id, seats);
        if (updated == 0) {
            if (!eventRespository.existById(id)) {
                throw new EventNotFoundException(id);
            }
            throw new NotEnoughCapacityException(id);
        }

        return reservationsRepository.save(new Reservation(seats, id, idempotencyKey));
    }
}
