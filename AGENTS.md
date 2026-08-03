# AGENTS.md

Spring Boot 4.1 / Spring Cloud 2025.1.2 microservices on **Java 25** + **Gradle 9.5.1** (Kotlin DSL).
Seven independent service projects, each with its own `gradlew` — there is **no root build**.

## Build & test
- Always run Gradle from a service directory, e.g. `cd order-service && ./gradlew build`.
- `./gradlew build` — compile + test + assemble. `./gradlew build -x test` — skip tests (what every `Dockerfile` does). `./gradlew bootJar` — runnable fat jar. `./gradlew test` — run tests.
- `make build` and `make clean` work (shared via `infra/Makefile.java` which each service `Makefile` includes).
- **Do NOT use `make jar` or `make run-jar`: they are broken.** `make jar` runs `./gradlew ... Jar` (capital `J` is not a task — use `jar`/`bootJar`). `make run-jar` has a recipe line indented with 8 spaces instead of a tab (Make: "missing separator") and hardcodes `config-server.jar`. The README's `sed -i '11s/^        /\t/' ../infra/Makefile.java` is the one-off fix for that tab (run from a service dir); simpler to just skip these targets and use `./gradlew` + `java -jar` directly.
- JDK 25 must be installed locally (every `build.gradle.kts` uses `JavaLanguageVersion.of(25)`).
- Lombok + MapStruct run via annotation processors (no manual step). Tests are `@SpringBootTest` smoke tests only.

## Services & ports
k8s `containerPort`/`SERVER_PORT` are authoritative. Dockerfile `EXPOSE` values are STALE (do not trust them).

| Service           | Port | Role / data store                                  |
| ----------------- | ---- | -------------------------------------------------- |
| config-server     | 8888 | Spring Cloud Config Server (git-backed, see below) |
| discovery-server  | 8761 | Eureka                                            |
| api-gateway       | 9000 | Spring Cloud Gateway; OAuth2 client + TokenRelay  |
| product-service   | 8081 | MongoDB (product-db)                              |
| order-service     | 8082 | PostgreSQL (order-db), JPA, resilience4j, AMQ outbox|
| inventory-service | 8083 | MySQL (inventory-db), AMQP listener               |
| notification-service | 8084 | RabbitMQ listener, mail (mailtrap)              |

- Startup order for local runs: `config-server` → `discovery-server` → `api-gateway` + business services.
- api-gateway routes by logical service name (`lb://product-service`, `lb://order-service`, `lb://inventory-service`) on paths `/api/v1/product/**`, `/api/v1/order/**`, `/api/v1/inventory/**`. Downstream services must have the same OAuth2 resource-server config to accept the relayed token.

## Centralized config
- Runtime config comes from the **Spring Cloud Config Server**, which is backed by a remote git repo: `github.com/hatsem78/microservices-config-data` (note creds are checked into `config-server/src/main/resources/application.yaml`).
- The local `config-data/` directory mirrors that repo's per-service YAMLs (including `nofitication-service-pro.yml` for the prod profile). Edit here / push to that repo, NOT `src/main/resources/application.yaml`.
- Each service's `application.yaml` only sets `spring.application.name` and `spring.config.import: optional:configserver:http://localhost:8888`. "optional:" means a service boots even if config-server is down, but it won't get centralized config.

## Local infra (`docker-compose.yml`)
- Requires an external Docker network: `docker network create microservice`, then `docker compose -f docker-compose.yml up -d`.
- Brings up: MongoDB(27017), MySQL(3306, db `inventory-db`), PostgreSQL(5432 `order-db`, 5433 `keycloak-db`), Keycloak(8080, realm `microservice`, admin/admin), RabbitMQ(5672/15672), grafana/otel-lgtm(3000/4317/4318).
- Keycloak OIDC token endpoint: `http://localhost:8080/realms/microservice/protocol/openid-connect/token`.
- `docker_clean.sh` destroys all containers/images/volumes/networks (destructive; the repo is **not** a git repo).
- RabbitMQ shovel plugin (README): `docker exec -it rabbitmq rabbitmq-plugins enable rabbitmq_shovel rabbitmq_shovel_management`.

## Tests need infra
- A `@SpringBootTest` loads the real context: it imports the config-server (optional/tolerated) but also attempts Eureka registration and live DB connections (e.g. order-service points at `localhost:5432/order-db`). So `./gradlew test` / `make build` will fail without MongoDB/MySQL/Postgres/Keycloak/RabbitMQ + config-server + discovery running. That's exactly why Dockerfiles build with `-x test`.

## k8s / deploy
- `kubectl apply -f k8s/` (README spells it `applay`). k8s injects config via env (`SPRING_CLOUD_CONFIG_ENABLED=false`, `EUREKA_CLIENT_ENABLED=false`, `SPRING_PROFILES_ACTIVE=k8s`), so k8s pods do **not** need config-server or discovery-server. DB/Rabbit/Mongo hosts point at in-cluster service names (e.g. `keycloak`, `rabbitmq`, `mongodb`, `inventory-db`).
- Keycloak realm is loaded from a configmap: `kubectl create configmap keycloak-realm-config --from-file=k8s/ecommerce-realm.json` (the JSON lives in `k8s/`), then deploy `k8s/security-observability.yaml`.
- Minikube flow: `minikube image load <image>:latest` → `kubectl apply -f k8s/`. Gateway NodePort is `30000`.
- k8s env vars for secrets use placeholder values in the YAMLs (e.g. `TU_PASSWORD_MAILTRAP`, `hlUwUiQHdev2xisCajv0mcb0ZzBLiN3Y`); replace before real deploys / pull from a secret store.

## Odds & ends (from README — easy to miss)
- Eureka multiple-instance dev VM args (README typo `{$random.uuid}` → `${...}`): `-Dserver.port=0 -Deureka.instance.instance-id=${spring.application.name}:${random.uuid}`, plus enable "Allow multiple instances" in the Eureka dashboard.
- Maintenance/broadcast notices go through `spring-boot-starter-actuator` (present in all services); expose `/actuator/health` etc.
- OTel export endpoint is `http://localhost:4318/v1/{traces,logs,metrics}` (the grafana/otel-lgtm stack); log pattern includes `trace_id`/`span_id`.
- Google app password for mail (README): spaces stripped, e.g. `eogy vofs tsmf egck` → `eogyvofstsmfegck`.
