package io.github.ikersanje10.reservationslab;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.doAnswer;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import io.github.ikersanje10.reservationslab.domain.repository.ReservationsRepository;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@Import(TestContainerConfiguration.class)
public class ReservationIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private JdbcTemplate jdbc;

    @MockitoSpyBean
    private ReservationsRepository reservationsRepository;

    private final HttpClient httpClient = HttpClient.newHttpClient();

    @Test
    void createsReservationAndDeductsSeats() throws Exception {
        Long eventId = createEvent(5);

        var response = sendReservation(eventId, 2, UUID.randomUUID());

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(jdbc.queryForObject(
                "SELECT seats FROM reservations WHERE event_id = ?",
                Integer.class, eventId)).isEqualTo(2);
        assertEventState(eventId, 3, 1);
    }

    @Test
    void onlyOnePurchaseGetsTheLastSeat() {
        Long eventId = createEvent(1);

        var first = httpClient.sendAsync(
                reservationRequest(eventId, 1, UUID.randomUUID()),
                HttpResponse.BodyHandlers.ofString());
        var second = httpClient.sendAsync(
                reservationRequest(eventId, 1, UUID.randomUUID()),
                HttpResponse.BodyHandlers.ofString());

        assertThat(List.of(first.join().statusCode(), second.join().statusCode()))
                .containsExactlyInAnyOrder(200, 409);
        assertEventState(eventId, 0, 1);
    }

    @Test
    void returnsSameReservationForConcurrentRequestsWithSameKey() {
        Long eventId = createEvent(5);
        HttpRequest request = reservationRequest(eventId, 2, UUID.randomUUID());

        var first = httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString());
        var second = httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString());

        var firstResponse = first.join();
        var secondResponse = second.join();

        assertThat(firstResponse.statusCode())
                .as("First response: %s", firstResponse.body())
                .isEqualTo(200);
        assertThat(secondResponse.statusCode())
                .as("Second response: %s", secondResponse.body())
                .isEqualTo(200);
        assertThat(secondResponse.body()).isEqualTo(firstResponse.body());
        var retry = httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString()).join();
        assertThat(retry.statusCode()).isEqualTo(200);
        assertThat(retry.body()).isEqualTo(firstResponse.body());
        assertEventState(eventId, 3, 1);
    }

    @Test
    void rejectsSameKeyWithDifferentSeatCountOrEvent() throws Exception {
        Long eventId = createEvent(5);
        Long otherEventId = createEvent(5);
        UUID key = UUID.randomUUID();

        var first = sendReservation(eventId, 2, key);
        var second = sendReservation(eventId, 3, key);
        var otherEvent = sendReservation(otherEventId, 2, key);

        assertThat(first.statusCode()).isEqualTo(200);
        for (var conflict : List.of(second, otherEvent)) {
            assertThat(conflict.statusCode()).isEqualTo(409);
            assertThat(conflict.body()).contains("Idempotency-Key already used");
        }
        assertEventState(eventId, 3, 1);
        assertEventState(otherEventId, 5, 0);
    }

    @Test
    void rollsBackSeatDeductionAndReservationOnFailure() throws Exception {
        Long eventId = createEvent(5);
        AtomicBoolean saveCompleted = new AtomicBoolean();

        doAnswer(invocation -> {
            invocation.callRealMethod();
            saveCompleted.set(true);
            throw new IllegalStateException("Forced failure after saving reservation");
        }).when(reservationsRepository).save(argThat(
                reservation -> reservation != null
                        && eventId.equals(reservation.getEvent_id())));

        var response = sendReservation(eventId, 2, UUID.randomUUID());

        assertThat(response.statusCode()).isEqualTo(500);
        assertThat(saveCompleted.get()).as("The real save completed before the failure").isTrue();
        assertEventState(eventId, 5, 0);
    }

    @Test
    void rejectsZeroSeatsWithoutChangingEvent() throws Exception {
        Long eventId = createEvent(5);

        var response = sendReservation(eventId, 0, UUID.randomUUID());

        assertThat(response.statusCode()).isEqualTo(400);
        assertEventState(eventId, 5, 0);
    }

    @Test
    void returnsNotFoundForMissingEvent() throws Exception {
        var response = sendReservation(Long.MAX_VALUE, 1, UUID.randomUUID());

        assertThat(response.statusCode()).isEqualTo(404);
    }

    private Long createEvent(int capacity) {
        return jdbc.queryForObject("""
                INSERT INTO events (name, event_capacity)
                VALUES (?, ?)
                RETURNING id
                """, Long.class, "Test " + UUID.randomUUID(), capacity);
    }

    private HttpResponse<String> sendReservation(Long eventId, int seats, UUID key)
            throws java.io.IOException, InterruptedException {
        return httpClient.send(
                reservationRequest(eventId, seats, key),
                HttpResponse.BodyHandlers.ofString());
    }

    private HttpRequest reservationRequest(Long eventId, int seats, UUID key) {
        return HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port
                        + "/events/" + eventId + "/reservations?seats=" + seats))
                .timeout(Duration.ofSeconds(10))
                .header("Idempotency-Key", key.toString())
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();
    }

    private void assertEventState(Long eventId, int capacity, long reservationCount) {
        assertThat(jdbc.queryForObject(
                "SELECT event_capacity FROM events WHERE id = ?",
                Integer.class, eventId)).isEqualTo(capacity);
        assertThat(jdbc.queryForObject(
                "SELECT count(*) FROM reservations WHERE event_id = ?",
                Long.class, eventId)).isEqualTo(reservationCount);
    }
}