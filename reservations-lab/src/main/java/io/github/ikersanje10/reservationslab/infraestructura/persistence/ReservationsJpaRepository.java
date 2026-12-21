package io.github.ikersanje10.reservationslab.infraestructura.persistence;

import java.util.UUID;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.NativeQuery;


public interface ReservationsJpaRepository extends JpaRepository<ReservationsEntity, Long> {

    Optional<ReservationsEntity> findByIdempotencyKey(UUID idempotencyKey);

    @NativeQuery("SELECT 1 FROM pg_advisory_xact_lock(hashtextextended(CAST(?1 AS text), 0))")
    int lockIdempotencyKey(UUID idempotencyKey);

}
