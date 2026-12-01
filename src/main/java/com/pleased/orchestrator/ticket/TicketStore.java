package com.pleased.orchestrator.ticket;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

/** In-memory stand-in for the downstream call to pleased-core. */
@Component
public class TicketStore {

    private final Map<String, Ticket> tickets = new ConcurrentHashMap<>();

    public Ticket create(Caller caller, CreateTicketRequest request) {
        Ticket ticket = new Ticket(UUID.randomUUID().toString(), caller.workspaceId(), caller.clientApplicationId(),
                request.subject(), request.description(), Instant.now());
        tickets.put(ticket.id(), ticket);
        return ticket;
    }

    public List<Ticket> findAll(String workspaceId) {
        return tickets.values().stream().filter(t -> t.workspaceId().equals(workspaceId)).toList();
    }

    public Optional<Ticket> find(String workspaceId, String id) {
        return Optional.ofNullable(tickets.get(id)).filter(t -> t.workspaceId().equals(workspaceId));
    }
}
