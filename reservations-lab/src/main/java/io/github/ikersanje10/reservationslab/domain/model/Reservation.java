package io.github.ikersanje10.reservationslab.domain.model;

import java.util.UUID;

public class Reservation {

    private Long id;
    private Integer seats;
    private Long event_id;
    private UUID idempotency_key;

    public Reservation(Integer seats, Long event_id, UUID idempotency_key) {
        this.seats = seats;
        this.event_id = event_id;
        this.idempotency_key = idempotency_key;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getSeats() {
        return seats;
    }

    public void setSeats(Integer seats) {
        this.seats = seats;
    }

    public Long getEvent_id() {
        return event_id;
    }

    public void setEvent_id(Long event_id) {
        this.event_id = event_id;
    }

    public UUID getIdempotencyKey() {
        return idempotency_key;
    }

    public void setIdempotencyKey(UUID idempotency_key) {
        this.idempotency_key = idempotency_key;
    }

}
