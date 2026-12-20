package io.github.ikersanje10.reservationslab.infraestructura.persistence;

import org.springframework.stereotype.Repository;

import io.github.ikersanje10.reservationslab.domain.model.Reservation;
import io.github.ikersanje10.reservationslab.domain.repository.ReservationsRepository;

@Repository
public class ReservationsJpaRepositoryImp implements ReservationsRepository {

    private final ReservationsJpaRepository reservationsJpaRepository;

    public ReservationsJpaRepositoryImp(ReservationsJpaRepository reservationsJpaRepository) {
        this.reservationsJpaRepository = reservationsJpaRepository;
    }

    @Override
    public Reservation save(Reservation reservation) {
        ReservationsEntity reserva = reservationsJpaRepository.save(toEntity(reservation));

        return toDomain(reserva);
    }

    public Reservation toDomain(ReservationsEntity reservationsEntity) {
        Reservation reservation = new Reservation(reservationsEntity.getSeats(), reservationsEntity.getEvent_id());
        reservation.setId(reservationsEntity.getId());
        return reservation;
    }

    public ReservationsEntity toEntity(Reservation reservation) {
        return new ReservationsEntity(reservation.getSeats(), reservation.getEvent_id());
    }

}
