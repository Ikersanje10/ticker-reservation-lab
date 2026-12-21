ALTER TABLE reservations 
    ADD CONSTRAINT uk_reservations_idempotency_key
    UNIQUE (idempotency_key)