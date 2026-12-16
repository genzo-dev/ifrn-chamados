run-dev-build:
	docker compose --env-file .envs/.env.dev -f infra/docker-compose.yml -f infra/docker-compose.dev.yml up --build

run-dev:
	docker compose --env-file .envs/.env.dev -f infra/docker-compose.yml -f infra/docker-compose.dev.yml up

down-dev: 
	docker compose --env-file .envs/.env.dev -f infra/docker-compose.yml -f infra/docker-compose.dev.yml down

down-dev-vol:
	docker compose --env-file .envs/.env.dev -f infra/docker-compose.yml -f infra/docker-compose.dev.yml down -v

run-test:
	docker compose --env-file .envs/.env.test -f infra/docker-compose.yml -f infra/docker-compose.test.yml up

down-test: 
	docker compose --env-file .envs/.env.test -f infra/docker-compose.yml -f infra/docker-compose.test.yml down

# --- PROVISION-REQUESTER ---

provision-legacy-requester: export LEGACY_REQUESTER_EMAIL := $(value EMAIL)
provision-legacy-requester:
	@test -n "$$LEGACY_REQUESTER_EMAIL" || { \
		printf '%s\n' 'Uso: make provision-legacy-requester EMAIL=solicitante@exemplo.com'; \
		exit 2; \
	}
	docker compose --env-file .envs/.env.dev \
		-f infra/docker-compose.yml -f infra/docker-compose.dev.yml \
		run --rm --no-deps ifrn-chamados-backend \
		sh -c './mvnw -q -DskipTests package && exec java -jar target/chamados-0.0.1-SNAPSHOT.jar --provision-legacy-requester="$$1"' \
		sh "$$LEGACY_REQUESTER_EMAIL"
