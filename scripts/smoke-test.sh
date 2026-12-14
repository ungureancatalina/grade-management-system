#!/usr/bin/env bash
# Quick check that every piece answers, through the gateway.
# Run it after 'docker compose up --build'.
set -e
GATEWAY=${GATEWAY:-http://localhost:8080}

echo "grades-service health:"
curl -fsS http://localhost:8081/actuator/health; echo
echo "reports-service health:"
curl -fsS http://localhost:8082/actuator/health; echo
echo "gateway health:"
curl -fsS "$GATEWAY/actuator/health"; echo
echo "students through the gateway:"
curl -fsS "$GATEWAY/api/students"; echo
echo "subjects through the gateway:"
curl -fsS "$GATEWAY/api/subjects"; echo
echo "grades through the gateway:"
curl -fsS "$GATEWAY/api/grades"; echo
echo "reports ping through the gateway:"
curl -fsS "$GATEWAY/api/reports/ping"; echo
echo
echo "All endpoints answered."
