# ticker-reservation-labasdasdasd

`POST /events/{id}/reservations?seats=N` requires an `Idempotency-Key` UUID.
Reusing the key for the same event and seat count returns the original reservation
with `200 OK`, even for concurrent requests, without reducing capacity again.
Reusing it for a different event or seat count returns `409 Conflict`.