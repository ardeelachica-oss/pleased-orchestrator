package com.pleased.orchestrator.core;

import java.time.Duration;
import java.util.Map;
import java.util.Optional;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Which pleased-core serves each workspace. pleased-core is deployed once per workspace (later: the core_instances
 * registry). PoC: a workspace without its own entry uses the "default" entry, so any workspace can create tickets.
 */
@ConfigurationProperties("orchestrator.pleased-core")
public record PleasedCoreProperties(Duration connectTimeout, Duration readTimeout, Map<String, Workspace> workspaces) {

    public static final String DEFAULT_WORKSPACE = "default";

    public Optional<Workspace> workspace(String workspaceId) {
        return Optional.ofNullable(workspaces)
                .map(all -> all.getOrDefault(workspaceId, all.get(DEFAULT_WORKSPACE)));
    }

    public record Workspace(String url, String brandSubdomain, String apiToken) {
    }
}
