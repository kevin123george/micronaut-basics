#!/usr/bin/env bash
# Walks through register -> login -> create task -> list tasks against a
# running instance (./gradlew run or IntelliJ, on localhost:8080 by default).
#
# Usage:
#   ./scripts/try-it.sh
#   ./scripts/try-it.sh you@example.com "some password"
#   BASE_URL=http://localhost:8081 ./scripts/try-it.sh
set -euo pipefail

BASE_URL="${BASE_URL:-http://localhost:8080}"
EMAIL="${1:-demo-$(date +%s)@example.com}"
PASSWORD="${2:-correct horse battery staple}"

echo "== Registering $EMAIL =="
curl -s -X POST "$BASE_URL/register" -H 'Content-Type: application/json' \
  -d "{\"email\":\"$EMAIL\",\"password\":\"$PASSWORD\"}"
echo
echo

echo "== Logging in =="
TOKEN=$(curl -s -X POST "$BASE_URL/login" -H 'Content-Type: application/json' \
  -d "{\"username\":\"$EMAIL\",\"password\":\"$PASSWORD\"}" \
  | python3 -c "import json,sys; print(json.load(sys.stdin)['access_token'])")
echo "Token acquired."
echo

echo "== Creating a task =="
curl -s -X POST "$BASE_URL/tasks" -H "Authorization: Bearer $TOKEN" \
  -H 'Content-Type: application/json' -d '{"title":"Try it out"}'
echo
echo

echo "== Listing tasks =="
curl -s "$BASE_URL/tasks" -H "Authorization: Bearer $TOKEN"
echo
echo

echo "Also open, no token needed:"
echo "  $BASE_URL/dashboard.html"
echo "  $BASE_URL/hello"
