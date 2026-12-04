package com.pleased.orchestrator.me;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import com.pleased.orchestrator.ticket.Caller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@Tag(name = "Me", description = "Who the credential belongs to; Zapier's auth test and connection label")
public class MeController {

    @GetMapping("/v1/me")
    @Operation(summary = "The calling credential's workspace and app (any scope)",
            description = "Built from the gateway headers only. defaultName is the label to show on a connection.")
    public Me me(
            @Parameter(description = "Set by the gateway authorizer", example = "pleased-tech-team")
            @RequestHeader(value = "X-Workspace-Id", required = false) String workspaceId,
            @Parameter(description = "Set by the gateway authorizer", example = "postman")
            @RequestHeader(value = "X-Client-Application-Id", required = false) String clientApplicationId,
            @Parameter(description = "Set by the gateway authorizer", example = "ticket.read ticket.create")
            @RequestHeader(value = "X-Scopes", required = false) String scopes) {
        Caller caller = Caller.fromGatewayHeaders(workspaceId, clientApplicationId, scopes);
        return new Me(caller.workspaceId(), caller.workspaceId(), caller.clientApplicationId(),
                caller.scopes().stream().sorted().toList());
    }

    public record Me(String defaultName, String workspaceId, String clientApplicationId, List<String> scopes) {
    }
}
