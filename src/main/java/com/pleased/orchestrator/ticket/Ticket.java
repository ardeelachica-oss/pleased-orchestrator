package com.pleased.orchestrator.ticket;

import java.time.Instant;

import io.swagger.v3.oas.annotations.media.Schema;

public record Ticket(
        @Schema(example = TicketApiExamples.TICKET_ID) String id,
        @Schema(description = "From X-Workspace-Id", example = TicketApiExamples.WORKSPACE_ID) String workspaceId,
        @Schema(description = "From X-Client-Application-Id", example = TicketApiExamples.CLIENT_APPLICATION_ID)
        String createdByClientApplicationId,
        @Schema(example = "Order #10423 arrived damaged") String subject,
        @Schema(example = "Customer reports the box was crushed and two items are broken. Photos sent by email.")
        String description,
        @Schema(description = "UTC", example = "2026-12-02T09:15:00.123Z") Instant createdAt) {
}
