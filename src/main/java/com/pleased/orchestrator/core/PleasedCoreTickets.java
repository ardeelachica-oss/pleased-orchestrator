package com.pleased.orchestrator.core;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import com.pleased.orchestrator.core.PleasedCoreProperties.Workspace;

/**
 * Creates tickets through pleased-core's existing client API with the workspace's API token. Each call runs as the
 * admin who minted that token; the PoC's stand-in for the private API the RFC plans.
 */
@Component
@EnableConfigurationProperties(PleasedCoreProperties.class)
public class PleasedCoreTickets {

    private static final Logger log = LoggerFactory.getLogger(PleasedCoreTickets.class);
    private static final String CREATE_TICKET_PATH = "/api/v1/support/tickets";
    private static final String BRAND_HEADER = "brand-subdomain";
    private static final int SUCCESS = 10000;
    private static final ParameterizedTypeReference<CoreResponse<CoreTicket>> TICKET_RESPONSE =
            new ParameterizedTypeReference<>() {
            };

    private final PleasedCoreProperties properties;
    private final RestClient http;

    public PleasedCoreTickets(RestClient.Builder builder, PleasedCoreProperties properties) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(properties.connectTimeout());
        requestFactory.setReadTimeout(properties.readTimeout());
        this.properties = properties;
        this.http = builder.requestFactory(requestFactory)
                // pleased-core reports failures in the body's code; read it whatever the HTTP status
                .defaultStatusHandler(status -> true, (request, response) -> {
                })
                .build();
    }

    public long create(String workspaceId, String subject, String description) {
        Workspace workspace = connected(workspaceId);
        CoreResponse<CoreTicket> response = post(workspaceId, workspace, Map.of("subject", subject,
                "description", description));
        if (response == null || response.code() != SUCCESS || response.data() == null) {
            int code = response == null ? 0 : response.code();
            log.warn("pleased-core refused the ticket for workspace {}, code {}", workspaceId, code);
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "pleased-core refused the ticket (code " + code + ")");
        }
        log.info("pleased-core ticket {} created for workspace {}", response.data().id(), workspaceId);
        return response.data().id();
    }

    private Workspace connected(String workspaceId) {
        Workspace workspace = properties.workspace(workspaceId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN,
                        "no pleased-core configured for this workspace"));
        if (workspace.apiToken() == null || workspace.apiToken().isBlank()) {
            log.warn("No pleased-core API token configured for workspace {}", workspaceId);
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "pleased-core not configured");
        }
        return workspace;
    }

    private CoreResponse<CoreTicket> post(String workspaceId, Workspace workspace, Map<String, String> body) {
        try {
            return http.post()
                    .uri(workspace.url() + CREATE_TICKET_PATH)
                    .header(HttpHeaders.AUTHORIZATION, workspace.apiToken())
                    .header(BRAND_HEADER, workspace.brandSubdomain())
                    .body(body)
                    .retrieve()
                    .body(TICKET_RESPONSE);
        } catch (RestClientException e) {
            log.warn("pleased-core unavailable for workspace {}: {}", workspaceId, e.getClass().getSimpleName());
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "pleased-core unavailable");
        }
    }

    private record CoreResponse<T>(int code, T data) {
    }

    private record CoreTicket(Long id) {
    }
}
