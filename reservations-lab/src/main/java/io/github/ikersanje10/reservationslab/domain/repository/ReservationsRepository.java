package io.github.ikersanje10.reservationslab.domain.repository;

import java.util.Optional;
import java.util.UUID;

import io.github.ikersanje10.reservationslab.domain.model.Reservation;

public interface ReservationsRepository {

    Reservation save(Reservation reservation);

    Optional<Reservation> findByIdempotencyKey(UUID idempotencyKey);

    void lockIdempotencyKey(UUID idempotencyKey);
}
