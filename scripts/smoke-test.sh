#!/usr/bin/env bash
# Quick check that every piece answers, through the gateway.
# Run it after 'docker compose up --build'.
set -e
GATEWAY=${GATEWAY:-http://localhost:8080}

echo "grades-service health:"
curl -fsS http://localhost:8081/actuator/health; echo
echo "reports-service health:"
curl -fsS http://localhost:8082/actuator/health; echo
echo "auth-service health:"
curl -fsS http://localhost:8083/actuator/health; echo
echo "gateway health:"
curl -fsS "$GATEWAY/actuator/health"; echo
echo "teacher login through the gateway:"
login=$(curl -fsS "$GATEWAY/api/auth/login" -H 'Content-Type: application/json' \
  -d '{"username":"teacher","password":"Teacher123"}')
token=$(echo "$login" | sed -n 's/.*"token":"\([^"]*\)".*/\1/p')
test -n "$token"
auth="Authorization: Bearer $token"
trap 'curl -fsS -X POST -H "$auth" "$GATEWAY/api/auth/logout"' EXIT
curl -fsS -H "$auth" "$GATEWAY/api/auth/me"; echo
echo "students through the gateway:"
curl -fsS -H "$auth" "$GATEWAY/api/students"; echo
echo "subjects through the gateway:"
curl -fsS -H "$auth" "$GATEWAY/api/subjects"; echo
echo "grades through the gateway:"
curl -fsS -H "$auth" "$GATEWAY/api/grades"; echo
echo "reports overview through the gateway:"
curl -fsS -H "$auth" "$GATEWAY/api/reports/overview"; echo
echo
echo "All endpoints answered."
