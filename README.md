# Library

A Spring Boot application with a PostgreSQL database managed via Docker.

## Requirements
- Java 25
- Docker & Docker Compose
- Make (optional, but recommended)


## How to use it

### Linux/macos
We use a `Makefile` to automate the database health checks and environment validation.
1. **Set environment variables**:
```bash
export DB_USER=admin
export DB_PASSWORD=toor
```
2. **Commands**:
   - `make test` - Validates environment, starts DB, and runs tests.
   - `make run_app` - Starts DB and runs the Spring Boot application.
   - `make build` - Compiles the project and creates a JAR (skips tests).
   - `make docker_reset` - Deletes database volumes and starts with a clean state.


### Windows (without `make`)

1. **Set environment variables**
```bash
$env:DB_USER="admin"
$env:DB_PASSWORD="toor"
```
2. **Execution**:
    - **Start Database**: `docker-compose up -d`
    - **Run Tests**: `.\mvnw test`
    - **Run Application**: `.\mvnw spring-boot:run`
    - **Build Application**: `.\mvnw clean install -DskipTests`