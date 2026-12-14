# Starts only PostgreSQL, for when the services run from the IDE.
docker compose up -d postgres
Write-Output "PostgreSQL is on localhost:5432, database gradesdb, user grades."
Write-Output "Now run GradesServiceApplication, ReportsServiceApplication, ApiGatewayApplication,"
Write-Output "and 'npm run dev' inside frontend/."
