# pleased-orchestrator (PoC)

Stand-in **API Orchestrator** (the Public API) behind the AWS API Gateway PoC
([integration-gateway-api](https://github.com/ardeelachica-oss/integration-gateway-api)). Throwaway proof-of-concept code;
the real Orchestrator is owned by the Integration Service track.

```mermaid
flowchart LR
    C[Client] -->|Bearer key / JWT| GW[API Gateway<br/>LocalStack :4566]
    GW -->|authorizer| ID[pleased-identity :9000]
    GW -->|/v1/* + X-Workspace-Id, X-Client-Application-Id, X-Scopes| OR[pleased-orchestrator :8081]
    OR -.->|later| CORE[pleased-core]
```

## Endpoints

| Method | Path | Scope | Notes |
|---|---|---|---|
| POST | `/v1/tickets` | `ticket.create` | Body `{"subject","description"}`; 201 with the ticket |
| GET | `/v1/tickets` | `ticket.read` | Caller's workspace only |
| GET | `/v1/tickets/{id}` | `ticket.read` | 404 for another workspace's ticket |

Identity comes **only** from the gateway headers. Missing `X-Workspace-Id` → 401, missing scope → 403. Tickets are kept
in memory (stand-in for the pleased-core call). This is safe only if the service is reachable through the gateway alone.

## Run

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
mvn spring-boot:run                      # :8081 (ORCHESTRATOR_PORT to change)
./scripts/smoke.sh direct                # no gateway needed
```

Through the gateway (pleased-identity on :9000 first):

```bash
cd ../integration-gateway-api
ORCHESTRATOR_URL=http://host.docker.internal:8081 docker compose up -d --force-recreate localstack
cd ../pleased-orchestrator && ./scripts/smoke.sh gateway
```
