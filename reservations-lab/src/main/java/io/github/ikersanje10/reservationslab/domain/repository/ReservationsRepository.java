package io.github.ikersanje10.reservationslab.domain.repository;

import io.github.ikersanje10.reservationslab.domain.model.Reservation;

public interface ReservationsRepository {

    Reservation save(Reservation reservation);
}
