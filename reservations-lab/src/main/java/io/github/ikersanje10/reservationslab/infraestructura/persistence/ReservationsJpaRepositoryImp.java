package io.github.ikersanje10.reservationslab.infraestructura.persistence;

import java.util.Optional;
import java.util.UUID;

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

    @Override
    public Optional<Reservation> findByIdempotencyKey(UUID idempotency_key) {

        return reservationsJpaRepository
                .findByIdempotencyKey(idempotency_key).map(this::toDomain);

    }

    @Override
    public void lockIdempotencyKey(UUID idempotencyKey) {
        reservationsJpaRepository.lockIdempotencyKey(idempotencyKey);
    }

    public Reservation toDomain(ReservationsEntity reservationsEntity) {
        Reservation reservation = new Reservation(reservationsEntity.getSeats(), reservationsEntity.getEvent_id(),
                reservationsEntity.getIdempotencyKey());
        reservation.setId(reservationsEntity.getId());
        return reservation;
    }

    public ReservationsEntity toEntity(Reservation reservation) {
        return new ReservationsEntity(reservation.getSeats(), reservation.getEvent_id(),
                reservation.getIdempotencyKey());
    }
}
