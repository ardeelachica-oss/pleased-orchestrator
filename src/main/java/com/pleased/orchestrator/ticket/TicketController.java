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
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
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
    @Operation(summary = "Create a ticket in the caller's workspace (scope ticket.create)",
            description = "The workspace and creator come from the gateway headers, never from the body. The ticket is "
                    + "created in the workspace's pleased-core; the id is pleased-core's ticket id. Without a "
                    + "description, the subject is used as the description.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(examples = {
                @ExampleObject(name = "Full ticket", value = TicketApiExamples.CREATE_REQUEST),
                @ExampleObject(name = "Subject only", value = TicketApiExamples.CREATE_MINIMAL_REQUEST)
            })),
            responses = {
                @ApiResponse(responseCode = "201", description = "Created", content = @Content(
                        examples = @ExampleObject(name = "Created ticket", value = TicketApiExamples.TICKET))),
                @ApiResponse(responseCode = "400", description = "subject is missing or blank", content = @Content(
                        examples = @ExampleObject(name = "Blank subject", value = TicketApiExamples.ERROR_BAD_REQUEST))),
                @ApiResponse(responseCode = "401", description = "X-Workspace-Id missing (call did not come through the gateway)",
                        content = @Content(examples = @ExampleObject(name = "Missing workspace", value = TicketApiExamples.ERROR_UNAUTHORIZED))),
                @ApiResponse(responseCode = "403", description = "X-Scopes does not include ticket.create, or no pleased-core is configured for the workspace (no own or default entry)",
                        content = @Content(examples = @ExampleObject(name = "Missing scope", value = TicketApiExamples.ERROR_FORBIDDEN))),
                @ApiResponse(responseCode = "502", description = "pleased-core refused the ticket",
                        content = @Content(examples = @ExampleObject(name = "Refused", value = TicketApiExamples.ERROR_BAD_GATEWAY))),
                @ApiResponse(responseCode = "503", description = "pleased-core unreachable or not configured for this workspace",
                        content = @Content(examples = @ExampleObject(name = "Unavailable", value = TicketApiExamples.ERROR_SERVICE_UNAVAILABLE)))
            })
    @ResponseStatus(HttpStatus.CREATED)
    public Ticket create(
            @Parameter(description = "Set by the gateway authorizer; set it yourself only when calling the Orchestrator directly",
                    example = TicketApiExamples.WORKSPACE_ID) @RequestHeader(value = WORKSPACE, required = false) String workspaceId,
            @Parameter(description = "Set by the gateway authorizer; set it yourself only when calling the Orchestrator directly",
                    example = TicketApiExamples.CLIENT_APPLICATION_ID) @RequestHeader(value = CLIENT_APPLICATION, required = false) String clientApplicationId,
            @Parameter(description = "Set by the gateway authorizer; set it yourself only when calling the Orchestrator directly",
                    example = TicketApiExamples.SCOPES) @RequestHeader(value = SCOPES, required = false) String scopes,
            @RequestBody CreateTicketRequest request) {
        Caller caller = Caller.fromGatewayHeaders(workspaceId, clientApplicationId, scopes);
        caller.validateScope("ticket.create");
        if (request.subject() == null || request.subject().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "subject is required");
        }
        return store.create(caller, request);
    }

    @GetMapping
    @Operation(summary = "List the caller's workspace tickets (scope ticket.read)",
            description = "Only tickets of the X-Workspace-Id workspace; an empty array when there are none.",
            responses = {
                @ApiResponse(responseCode = "200", description = "Tickets", content = @Content(
                        examples = @ExampleObject(name = "One ticket", value = TicketApiExamples.TICKET_LIST))),
                @ApiResponse(responseCode = "401", description = "X-Workspace-Id missing (call did not come through the gateway)",
                        content = @Content(examples = @ExampleObject(name = "Missing workspace", value = TicketApiExamples.ERROR_UNAUTHORIZED))),
                @ApiResponse(responseCode = "403", description = "X-Scopes does not include ticket.read",
                        content = @Content(examples = @ExampleObject(name = "Missing scope", value = TicketApiExamples.ERROR_FORBIDDEN)))
            })
    public List<Ticket> list(
            @Parameter(description = "Set by the gateway authorizer; set it yourself only when calling the Orchestrator directly",
                    example = TicketApiExamples.WORKSPACE_ID) @RequestHeader(value = WORKSPACE, required = false) String workspaceId,
            @Parameter(description = "Set by the gateway authorizer; set it yourself only when calling the Orchestrator directly",
                    example = TicketApiExamples.CLIENT_APPLICATION_ID) @RequestHeader(value = CLIENT_APPLICATION, required = false) String clientApplicationId,
            @Parameter(description = "Set by the gateway authorizer; set it yourself only when calling the Orchestrator directly",
                    example = TicketApiExamples.SCOPES) @RequestHeader(value = SCOPES, required = false) String scopes) {
        Caller caller = Caller.fromGatewayHeaders(workspaceId, clientApplicationId, scopes);
        caller.validateScope("ticket.read");
        return store.findAll(caller.workspaceId());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get one ticket; 404 if it belongs to another workspace (scope ticket.read)",
            responses = {
                @ApiResponse(responseCode = "200", description = "The ticket", content = @Content(
                        examples = @ExampleObject(name = "Ticket", value = TicketApiExamples.TICKET))),
                @ApiResponse(responseCode = "401", description = "X-Workspace-Id missing (call did not come through the gateway)",
                        content = @Content(examples = @ExampleObject(name = "Missing workspace", value = TicketApiExamples.ERROR_UNAUTHORIZED))),
                @ApiResponse(responseCode = "403", description = "X-Scopes does not include ticket.read",
                        content = @Content(examples = @ExampleObject(name = "Missing scope", value = TicketApiExamples.ERROR_FORBIDDEN))),
                @ApiResponse(responseCode = "404", description = "No such ticket in this workspace", content = @Content(
                        examples = @ExampleObject(name = "Not found", value = TicketApiExamples.ERROR_NOT_FOUND)))
            })
    public Ticket get(
            @Parameter(description = "Set by the gateway authorizer; set it yourself only when calling the Orchestrator directly",
                    example = TicketApiExamples.WORKSPACE_ID) @RequestHeader(value = WORKSPACE, required = false) String workspaceId,
            @Parameter(description = "Set by the gateway authorizer; set it yourself only when calling the Orchestrator directly",
                    example = TicketApiExamples.CLIENT_APPLICATION_ID) @RequestHeader(value = CLIENT_APPLICATION, required = false) String clientApplicationId,
            @Parameter(description = "Set by the gateway authorizer; set it yourself only when calling the Orchestrator directly",
                    example = TicketApiExamples.SCOPES) @RequestHeader(value = SCOPES, required = false) String scopes,
            @Parameter(description = "id returned by POST /v1/tickets", example = TicketApiExamples.TICKET_ID)
            @PathVariable String id) {
        Caller caller = Caller.fromGatewayHeaders(workspaceId, clientApplicationId, scopes);
        caller.validateScope("ticket.read");
        return store.find(caller.workspaceId(), id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "ticket not found"));
    }
}
