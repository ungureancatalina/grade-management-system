-- auth-service keeps its accounts apart from the marks, so it gets a database
-- of its own inside the same PostgreSQL container.
--
-- PostgreSQL runs the files in this folder only the first time the data volume
-- is created. On a machine where the stack has already run once, create it by
-- hand instead:
--   docker exec gms-postgres psql -U grades -d gradesdb -c "create database authdb owner grades"
CREATE DATABASE authdb OWNER grades;
