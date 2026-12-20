package io.github.ikersanje10.reservationslab.infraestructura.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservationsJpaRepository extends JpaRepository<ReservationsEntity, Long> {

}
