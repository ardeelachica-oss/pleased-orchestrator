#!/bin/bash
# Mints a pleased-core API token for the Orchestrator: signs in to LOCAL pleased-core as a seeded test admin, asks for an
# API token (POST /api/v1/support/users/api-token, admins only), signs out, and prints an export line.
#   eval "$(./scripts/mint-core-api-token.sh)"   then start the Orchestrator in the same shell
#   CORE_URL (default http://localhost:8080) · CORE_BRAND (default) · CORE_ADMIN_EMAIL · CORE_PASSWORD
# Local test users only (pleased-coordinator's seed); never point this at a shared environment.
set -euo pipefail

CORE="${CORE_URL:-http://localhost:8080}"
BRAND="${CORE_BRAND:-default}"
EMAIL="${CORE_ADMIN_EMAIL:-local.admin@local.dev}"
PASSWORD="${CORE_PASSWORD:-Pleased123!}"
field() { node -e 'let s="";process.stdin.on("data",d=>s+=d).on("end",()=>{try{const j=JSON.parse(s);console.log(eval("j"+process.argv[1])??"")}catch(e){console.log("")}})' "$1"; }

login=$(node -e 'console.log(JSON.stringify({email:process.argv[1],password:process.argv[2]}))' -- "$EMAIL" "$PASSWORD" |
  curl -s -H 'Content-Type: application/json' --data-binary @- "$CORE/api/v1/auth/login")
session=$(echo "$login" | field '.data?.token')
if [ -z "$session" ]; then
  echo "Login failed (code $(echo "$login" | field .code)); is local pleased-core up and seeded?" >&2
  exit 1
fi
minted=$(curl -s -X POST -H "pl-access-token: $session" -H "brand-subdomain: $BRAND" \
  "$CORE/api/v1/support/users/api-token")
curl -s -o /dev/null -X POST -H "pl-access-token: $session" -H "brand-subdomain: $BRAND" "$CORE/api/v1/auth/logout"
token=$(echo "$minted" | field .data)
if [ -z "$token" ]; then
  echo "Minting failed (code $(echo "$minted" | field .code))" >&2
  exit 1
fi
echo "export ORCHESTRATOR_CORE_API_TOKEN='$token'"
