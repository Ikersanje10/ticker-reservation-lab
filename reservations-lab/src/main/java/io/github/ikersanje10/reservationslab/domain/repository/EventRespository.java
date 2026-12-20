package io.github.ikersanje10.reservationslab.domain.repository;

import java.util.List;
import java.util.Optional;

import io.github.ikersanje10.reservationslab.domain.model.Event;

public interface EventRespository {

    Event save(Event Event);

    Optional<Event> findById(Long id);

    Optional<Event> findByName(String name);

    boolean existById(Long id);

    boolean existByName(String name);

    List<Event> getAllEvents();

    int updateEventCapacity(Long id, int seats);
}
