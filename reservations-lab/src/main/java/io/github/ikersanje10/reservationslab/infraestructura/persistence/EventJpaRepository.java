package io.github.ikersanje10.reservationslab.infraestructura.persistence;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;

import io.github.ikersanje10.reservationslab.domain.model.Event;

public interface EventJpaRepository extends JpaRepository<EventEntity, Long> {
    boolean existsByName(String name);

    Optional<Event> findByName(String name);

    @Modifying
    @NativeQuery("""
            UPDATE events
            SET event_capacity = event_capacity - ?2
            WHERE id = ?1 AND event_capacity >= ?2
            """)
    int updateEventCapacity(Long id, int seats);
}
