package com.pleased.orchestrator.ticket;

import java.time.Instant;

public record Ticket(String id, String workspaceId, String createdByClientApplicationId,
                     String subject, String description, Instant createdAt) {
}
