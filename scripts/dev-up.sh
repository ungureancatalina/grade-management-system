#!/usr/bin/env bash
# Starts only PostgreSQL, for when the services run from the IDE.
set -e
docker compose up -d postgres
echo "PostgreSQL is on localhost:5432, database gradesdb, user grades."
echo "Now run GradesServiceApplication, ReportsServiceApplication, ApiGatewayApplication,"
echo "and 'npm run dev' inside frontend/."
