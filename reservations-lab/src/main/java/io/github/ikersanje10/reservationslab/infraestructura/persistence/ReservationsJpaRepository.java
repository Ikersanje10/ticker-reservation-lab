package io.github.ikersanje10.reservationslab.infraestructura.persistence;

import java.util.UUID;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;


public interface ReservationsJpaRepository extends JpaRepository<ReservationsEntity, Long> {

    Optional<ReservationsEntity> findByIdempotencyKey(UUID idempotencyKey);

}
