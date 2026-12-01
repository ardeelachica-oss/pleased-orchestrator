package com.pleased.orchestrator.ticket;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/** Who is calling, as decided by the gateway's authorizer and forwarded in headers. */
public record Caller(String workspaceId, String clientApplicationId, Set<String> scopes) {

    public static Caller fromGatewayHeaders(String workspaceId, String clientApplicationId, String scopes) {
        if (workspaceId == null || workspaceId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "missing X-Workspace-Id");
        }
        Set<String> scopeSet = scopes == null ? Set.of()
                : Arrays.stream(scopes.trim().split("\\s+")).filter(s -> !s.isEmpty()).collect(Collectors.toSet());
        return new Caller(workspaceId, clientApplicationId, scopeSet);
    }

    public void validateScope(String scope) {
        if (!scopes.contains(scope)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "missing scope " + scope);
        }
    }
}
