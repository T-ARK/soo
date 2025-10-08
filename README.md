Mini Online Cookbook — README

Summary of changes

- Switched database backend from SQLite to MySQL.
  - Updated `src/DBHelper.java` to use MySQL Connector/J (`com.mysql.cj.jdbc.Driver`).
  - Connection settings are now configurable through environment variables:
    - `MYSQL_HOST` (default: `localhost`)
    - `MYSQL_PORT` (default: `3306`)
    - `MYSQL_DB` (default: `cookbook`)
    - `MYSQL_USER` (default: `root`)
    - `MYSQL_PASS` (default: empty string)
  - Table creation SQL updated to MySQL-compatible DDL (INT AUTO_INCREMENT, VARCHAR, TEXT, ENGINE=InnoDB).
  - Missing-driver error messages and instructions updated to reference MySQL Connector/J.

What changed in source files

- `src/DBHelper.java`
  - Replaced SQLite driver and hard-coded SQLite URL with MySQL driver and an environment-driven connection URL.
  - Replaced SQLite-specific CREATE TABLE statements with MySQL-compatible DDL, using InnoDB engine for foreign key support.
  - Updated error handling to instruct how to add `mysql-connector-j-<version>.jar` to the classpath.

Why the change was made

- The project was configured to use SQLite (via `org.sqlite.JDBC`) but you supplied a MySQL Connector JAR (`mysql-connector-j-9.4.0.jar`). To use the provided driver and/or a remote MySQL server, the DB helper was switched to MySQL.

How to run the application (local dev)

1) Ensure you have the MySQL Connector JAR available in the repository (example: `src/mysql-connector-j-9.4.0.jar`). If you don't have it, download from https://dev.mysql.com/downloads/connector/j/ or use your own.

2) Start or ensure a MySQL server is running and reachable. For quick local testing you can use Docker:

```bash
# Start a MySQL container for local development
docker run --name cookbook-db -e MYSQL_ROOT_PASSWORD=secret -e MYSQL_DATABASE=cookbook -p 3306:3306 -d mysql:8
```

3) Set environment variables to match your MySQL server (example):

```bash
export MYSQL_HOST=localhost
export MYSQL_PORT=3306
export MYSQL_DB=cookbook
export MYSQL_USER=root
export MYSQL_PASS=secret
```

4) Compile and run the app with the MySQL Connector on the classpath:

```bash
javac -d out src/*.java
java -cp out:src/mysql-connector-j-9.4.0.jar src.Main
```

Notes about the database schema and migration

- The schema now uses MySQL types and `AUTO_INCREMENT` for primary keys. The `users`, `recipes`, and `favorites` tables are created automatically on first run with the above connection settings.

- If you have an existing SQLite database (`cookbook.db`) and want to migrate to MySQL, you must export and import data manually or with a migration tool. Basic steps:
  1. Export data from SQLite (e.g., using `.dump` in sqlite3) or a CSV per table.
  2. Create appropriate MySQL tables (the app will create them automatically on first connection).
  3. Import data into MySQL, taking care to map SQLite types to MySQL types and to set correct AUTO_INCREMENT values.

Alternatives and next steps

- If you intended to keep SQLite, revert `src/DBHelper.java` to the previous SQLite implementation and add the `sqlite-jdbc` JAR to the classpath instead.

- I can add a `docker-compose.yml` to spin up MySQL automatically and set environment variables.

- I can implement a fallback to choose SQLite if sqlite-jdbc is present, or MySQL if mysql connector is present.

Contact / help

If you'd like me to add migration scripts, a Docker Compose file, or automatic dependency management (Maven/Gradle), tell me which option you prefer and I'll implement it.
