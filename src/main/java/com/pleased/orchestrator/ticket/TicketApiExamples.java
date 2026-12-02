package com.pleased.orchestrator.ticket;

/** Synthetic sample payloads shown in Swagger UI. */
final class TicketApiExamples {

    static final String WORKSPACE_ID = "pleased-tech-team";
    static final String CLIENT_APPLICATION_ID = "3f9c2a7e5b1d4c8e9a6f0b2d4e6a8c1f";
    static final String SCOPES = "ticket.read ticket.create";
    static final String TICKET_ID = "6b1f3c9e-2d4a-4f7b-9c8e-1a2b3c4d5e6f";

    static final String CREATE_REQUEST = """
            {
              "subject": "Order #10423 arrived damaged",
              "description": "Customer reports the box was crushed and two items are broken. Photos sent by email."
            }""";

    static final String CREATE_MINIMAL_REQUEST = """
            {
              "subject": "Cannot log in to the mobile app"
            }""";

    static final String TICKET = """
            {
              "id": "6b1f3c9e-2d4a-4f7b-9c8e-1a2b3c4d5e6f",
              "workspaceId": "pleased-tech-team",
              "createdByClientApplicationId": "3f9c2a7e5b1d4c8e9a6f0b2d4e6a8c1f",
              "subject": "Order #10423 arrived damaged",
              "description": "Customer reports the box was crushed and two items are broken. Photos sent by email.",
              "createdAt": "2026-12-02T09:15:00.123Z"
            }""";

    static final String TICKET_LIST = """
            [
              {
                "id": "6b1f3c9e-2d4a-4f7b-9c8e-1a2b3c4d5e6f",
                "workspaceId": "pleased-tech-team",
                "createdByClientApplicationId": "3f9c2a7e5b1d4c8e9a6f0b2d4e6a8c1f",
                "subject": "Order #10423 arrived damaged",
                "description": "Customer reports the box was crushed and two items are broken. Photos sent by email.",
                "createdAt": "2026-12-02T09:15:00.123Z"
              }
            ]""";

    static final String ERROR_BAD_REQUEST = """
            {
              "timestamp": "2026-12-02T09:15:00.000+00:00",
              "status": 400,
              "error": "Bad Request",
              "path": "/v1/tickets"
            }""";

    static final String ERROR_UNAUTHORIZED = """
            {
              "timestamp": "2026-12-02T09:15:00.000+00:00",
              "status": 401,
              "error": "Unauthorized",
              "path": "/v1/tickets"
            }""";

    static final String ERROR_FORBIDDEN = """
            {
              "timestamp": "2026-12-02T09:15:00.000+00:00",
              "status": 403,
              "error": "Forbidden",
              "path": "/v1/tickets"
            }""";

    static final String ERROR_NOT_FOUND = """
            {
              "timestamp": "2026-12-02T09:15:00.000+00:00",
              "status": 404,
              "error": "Not Found",
              "path": "/v1/tickets/00000000-0000-0000-0000-000000000000"
            }""";

    private TicketApiExamples() {
    }
}
