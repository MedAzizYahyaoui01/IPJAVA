package tn.epi.smartparking.repository.impl;

import tn.epi.smartparking.model.ParkingSession;
import tn.epi.smartparking.repository.SessionRepository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Keeps the sessions in memory, by ticket id. They are lost when the application stops.
 */
public class InMemorySessionRepository implements SessionRepository {

    private final Map<String, ParkingSession> sessionsByTicket = new LinkedHashMap<>();

    @Override
    public List<ParkingSession> findAll() {
        return List.copyOf(sessionsByTicket.values());
    }

    @Override
    public Optional<ParkingSession.Active> findActiveByPlate(String plate) {
        for (ParkingSession session : sessionsByTicket.values()) {
            // Pattern matching for instanceof: test the type and get a typed variable in one step
            if (session instanceof ParkingSession.Active active && active.plate().equals(plate)) {
                return Optional.of(active);
            }
        }
        return Optional.empty();
    }

    @Override
    public ParkingSession save(ParkingSession session) {
        sessionsByTicket.put(session.ticketId(), session);
        return session;
    }
}
