# Starts only PostgreSQL, for when the services run from the IDE.
docker compose up -d postgres
Write-Output "PostgreSQL is on localhost:5432, databases gradesdb and authdb, user grades."
Write-Output "Now run GradesServiceApplication, AuthServiceApplication, ReportsServiceApplication, ApiGatewayApplication,"
Write-Output "and 'npm run dev' inside frontend/."
