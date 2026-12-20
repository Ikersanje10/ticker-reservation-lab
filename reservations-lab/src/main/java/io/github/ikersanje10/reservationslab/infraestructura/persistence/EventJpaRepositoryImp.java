package io.github.ikersanje10.reservationslab.infraestructura.persistence;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import io.github.ikersanje10.reservationslab.domain.model.Event;
import io.github.ikersanje10.reservationslab.domain.repository.EventRespository;

@Repository
public class EventJpaRepositoryImp implements EventRespository {

    private final EventJpaRepository eventJpaRepository;

    public EventJpaRepositoryImp(EventJpaRepository eventJpaRepository) {
        this.eventJpaRepository = eventJpaRepository;
    }

    @Override
    public Event save(Event event) {
        EventEntity eventEntity = eventJpaRepository.save(this.toEntity(event));

        return toDomain(eventEntity);
    }

    @Override
    public Optional<Event> findById(Long id) {
        return eventJpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<Event> findByName(String name) {
        return eventJpaRepository.findByName(name);
    }

    @Override
    public boolean existById(Long id) {
        return eventJpaRepository.existsById(id);
    }

    @Override
    public boolean existByName(String name) {
        return eventJpaRepository.existsByName(name);
    }

    @Override
    public List<Event> getAllEvents() {
        return eventJpaRepository.findAll()
                .stream()
                .map(this::toDomain)
                .toList();
    }

    public Event toDomain(EventEntity eventEntity) {
        return new Event(eventEntity.getId(), eventEntity.getName(), eventEntity.getCapacity());
    }

    public EventEntity toEntity(Event event) {
        return new EventEntity(event.getName(), event.getCapacity());
    }

    @Override
    public int updateEventCapacity(Long id, int seats) {
        return eventJpaRepository.updateEventCapacity(id, seats);
    }

}
