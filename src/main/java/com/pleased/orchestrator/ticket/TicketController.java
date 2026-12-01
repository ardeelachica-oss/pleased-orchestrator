package com.pleased.orchestrator.ticket;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/v1/tickets")
@Tag(name = "Tickets", description = "Called by the API Gateway only; X-* headers are set by its authorizer")
public class TicketController {

    private static final String WORKSPACE = "X-Workspace-Id";
    private static final String CLIENT_APPLICATION = "X-Client-Application-Id";
    private static final String SCOPES = "X-Scopes";

    private final TicketStore store;

    public TicketController(TicketStore store) {
        this.store = store;
    }

    @PostMapping
    @Operation(summary = "Create a ticket in the caller's workspace (scope ticket.create)")
    @ResponseStatus(HttpStatus.CREATED)
    public Ticket create(@RequestHeader(value = WORKSPACE, required = false) String workspaceId,
                         @RequestHeader(value = CLIENT_APPLICATION, required = false) String clientApplicationId,
                         @RequestHeader(value = SCOPES, required = false) String scopes,
                         @RequestBody CreateTicketRequest request) {
        Caller caller = Caller.fromGatewayHeaders(workspaceId, clientApplicationId, scopes);
        caller.validateScope("ticket.create");
        if (request.subject() == null || request.subject().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "subject is required");
        }
        return store.create(caller, request);
    }

    @GetMapping
    @Operation(summary = "List the caller's workspace tickets (scope ticket.read)")
    public List<Ticket> list(@RequestHeader(value = WORKSPACE, required = false) String workspaceId,
                             @RequestHeader(value = CLIENT_APPLICATION, required = false) String clientApplicationId,
                             @RequestHeader(value = SCOPES, required = false) String scopes) {
        Caller caller = Caller.fromGatewayHeaders(workspaceId, clientApplicationId, scopes);
        caller.validateScope("ticket.read");
        return store.findAll(caller.workspaceId());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get one ticket; 404 if it belongs to another workspace (scope ticket.read)")
    public Ticket get(@RequestHeader(value = WORKSPACE, required = false) String workspaceId,
                      @RequestHeader(value = CLIENT_APPLICATION, required = false) String clientApplicationId,
                      @RequestHeader(value = SCOPES, required = false) String scopes,
                      @PathVariable String id) {
        Caller caller = Caller.fromGatewayHeaders(workspaceId, clientApplicationId, scopes);
        caller.validateScope("ticket.read");
        return store.find(caller.workspaceId(), id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "ticket not found"));
    }
}
