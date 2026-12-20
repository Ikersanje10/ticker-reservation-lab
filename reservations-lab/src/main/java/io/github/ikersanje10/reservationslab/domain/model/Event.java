package io.github.ikersanje10.reservationslab.domain.model;

import io.github.ikersanje10.reservationslab.domain.exception.NotEnoughCapacityException;

public class Event {

    private Long id;
    private String name;
    private int capacity;

    public Event(String name, int capacity) {
        this.name = name;
        this.capacity = capacity;
    }

    public Event(long id, String name, int capacity) {
        this.id = id;
        this.name = name;
        this.capacity = capacity;
    }

    public boolean isEnoughCapacity(int seats) {
        return capacity - seats >= 0;
    }

    public void reserve(int seats) {
        if (!isEnoughCapacity(seats)) {
            throw new NotEnoughCapacityException(this.id);
        }

        capacity -= seats;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }
}
