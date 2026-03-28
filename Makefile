DOCKER_COMPOSE = docker-compose
MVN = ./mvnw

.PHONY: check-env check-db docker_up docker_down docker_reset build test run_app

check-env:
	@if [ -z "$(DB_USER)" ]; then echo "Error: DB_USER is not set in console."; exit 1; fi
	@if [ -z "$(DB_PASSWORD)" ]; then echo "Error: DB_PASSWORD is not set in console."; exit 1; fi
	@echo "Credentials detected."

check-db:
	@if [ -z "$$(docker ps -q -f name=db)" ]; then \
		echo "Database container not found. Starting..."; \
		$(DOCKER_COMPOSE) up -d; \
		echo "Waiting for Postgres to accept connections..."; \
		until docker exec $$(docker ps -q -f name=db) pg_isready -U $(DB_USER) > /dev/null 2>&1; do \
			sleep 1; \
		done; \
		echo "Database is ready!"; \
	fi

docker_up:
	$(DOCKER_COMPOSE) up -d

docker_down:
	$(DOCKER_COMPOSE) down

docker_reset:
	$(DOCKER_COMPOSE) down -v
	$(DOCKER_COMPOSE) up -d


build:
	$(MVN) clean install -DskipTests

test: check-env check-db
	$(MVN) test

run_app: check-env check-db
	$(MVN) spring-boot:run