package com.pleased.orchestrator.ticket;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

import com.pleased.orchestrator.core.PleasedCoreTickets;

/**
 * Tickets are created in pleased-core; reads still come from this memory (tickets created through this Orchestrator,
 * keyed by their pleased-core id) until pleased-core's read APIs are wired.
 */
@Component
public class TicketStore {

    private final Map<String, Ticket> tickets = new ConcurrentHashMap<>();
    private final PleasedCoreTickets pleasedCore;

    public TicketStore(PleasedCoreTickets pleasedCore) {
        this.pleasedCore = pleasedCore;
    }

    public Ticket create(Caller caller, CreateTicketRequest request) {
        String description = descriptionOrSubject(request);
        long coreId = pleasedCore.create(caller.workspaceId(), request.subject(), description);
        Ticket ticket = new Ticket(String.valueOf(coreId), caller.workspaceId(), caller.clientApplicationId(),
                request.subject(), description, Instant.now());
        tickets.put(ticket.id(), ticket);
        return ticket;
    }

    // pleased-core requires a description; the public API keeps it optional.
    private static String descriptionOrSubject(CreateTicketRequest request) {
        return request.description() == null || request.description().isBlank()
                ? request.subject()
                : request.description();
    }

    public List<Ticket> findAll(String workspaceId) {
        return tickets.values().stream().filter(t -> t.workspaceId().equals(workspaceId)).toList();
    }

    public Optional<Ticket> find(String workspaceId, String id) {
        return Optional.ofNullable(tickets.get(id)).filter(t -> t.workspaceId().equals(workspaceId));
    }
}
