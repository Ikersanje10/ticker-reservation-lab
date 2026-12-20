ALTER TABLE events
    DROP CONSTRAINT events_capacity_check,
    ADD CONSTRAINT events_capacity_nonnegative_check
        CHECK (event_capacity >= 0);