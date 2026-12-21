#!/usr/bin/env bash
# Starts only PostgreSQL, for when the services run from the IDE.
set -e
docker compose up -d postgres
echo "PostgreSQL is on localhost:5432, databases gradesdb and authdb, user grades."
echo "Now run GradesServiceApplication, AuthServiceApplication, ReportsServiceApplication, ApiGatewayApplication,"
echo "and 'npm run dev' inside frontend/."
