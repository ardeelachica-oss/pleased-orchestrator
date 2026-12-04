# pleased-orchestrator (PoC)

Stand-in **API Orchestrator** (the Public API) behind the AWS API Gateway PoC
([integration-gateway-api](https://github.com/ardeelachica-oss/integration-gateway-api)). Throwaway proof-of-concept code;
the real Orchestrator is owned by the Integration Service track.

```mermaid
flowchart LR
    C[Client] -->|Bearer key / JWT| GW[API Gateway<br/>LocalStack :4566]
    GW -->|authorizer| ID[pleased-identity :9000]
    GW -->|/v1/* + X-Workspace-Id, X-Client-Application-Id, X-Scopes| OR[pleased-orchestrator :8081]
    OR -->|POST /api/v1/support/tickets<br/>Authorization: API token, brand-subdomain| CORE[pleased-core :8080]
```

## Endpoints

| Method | Path | Scope | Notes |
|---|---|---|---|
| POST | `/v1/tickets` | `ticket.create` | Body `{"subject","description"}`; creates the ticket in the workspace's pleased-core, 201 with pleased-core's ticket id. No description → the subject is sent as the description (pleased-core requires one) |
| GET | `/v1/tickets` | `ticket.read` | Caller's workspace only |
| GET | `/v1/tickets/{id}` | `ticket.read` | 404 for another workspace's ticket |
| GET | `/v1/me` | any | `{"defaultName","workspaceId","clientApplicationId","scopes"}` from the gateway headers; `defaultName` (the workspace) is Zapier's connection label |

Identity comes **only** from the gateway headers. Missing `X-Workspace-Id` → 401, missing scope → 403. This is safe only
if the service is reachable through the gateway alone.

### pleased-core

| Setting | Where | Notes |
|---|---|---|
| Workspace → pleased-core | `orchestrator.pleased-core.workspaces[<id>]` in `application.properties` | `default` → `http://localhost:8080`, brand `default`, used by every workspace without its own entry (PoC: no workspace gating; all tickets land in the local pleased-core) |
| API token | `ORCHESTRATOR_CORE_API_TOKEN` | Minted by an admin of that workspace; `scripts/mint-core-api-token.sh` does it with the seeded local admin. Never committed |
| Failures | — | pleased-core unreachable or no token → 503; pleased-core refuses (body code ≠ 10000) → 502 |

The ticket is created as the admin who minted the token (pleased-core's existing client API); per-app attribution needs
the RFC's private API. Reads (`GET`) still come from memory: tickets created through this service, by pleased-core id.

## Run

Needs local pleased-core on :8080, seeded with the test users (pleased-coordinator `scripts/seed-local-db.sh`).

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
eval "$(./scripts/mint-core-api-token.sh)"   # sets ORCHESTRATOR_CORE_API_TOKEN in this shell
mvn spring-boot:run                      # :8081 (ORCHESTRATOR_PORT to change)
./scripts/smoke.sh direct                # no gateway needed; creates real tickets in pleased-core
```

Through the gateway (pleased-identity on :9000 first):

```bash
cd ../integration-gateway-api
ORCHESTRATOR_URL=http://host.docker.internal:8081 docker compose up -d --force-recreate localstack
cd ../pleased-orchestrator && ./scripts/smoke.sh gateway
```
