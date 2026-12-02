package com.pleased.orchestrator.ticket;

import io.swagger.v3.oas.annotations.media.Schema;

public record CreateTicketRequest(
        @Schema(description = "Short summary of the issue", example = "Order #10423 arrived damaged",
                requiredMode = Schema.RequiredMode.REQUIRED)
        String subject,
        @Schema(description = "Free-text details; optional",
                example = "Customer reports the box was crushed and two items are broken. Photos sent by email.")
        String description) {
}
