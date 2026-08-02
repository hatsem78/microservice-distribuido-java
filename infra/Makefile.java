clean:
	./gradlew clean --no-daemon

build: clean
	./gradlew build --no-daemon

jar:
	./gradlew clean build Jar --no-daemon

run-jar: jar
	java -Dio.netty.tryReflectionSetAccessible=true \
        -jar build/libs/config-server.jar




update-db:
	./gradlew flywayMigrate

db-scripts:
	./gradlew psql updateSQL -Pversion=V$(v)
	./gradlew oracle updateSQL -Pversion=V$(v)


help:
	@echo -e ""
	@echo -e "  Targets:"
	@echo -e ""
	@echo -e "    make clean                 Clean micro-service"
	@echo -e ""
	@echo -e "    make build                 Build micro-service"
	@echo -e ""
	@echo -e "    make jar                   Build the micro-service jar"
	@echo -e ""
	@echo -e "    make run-jar               Runs the micro-service jar"
	@echo -e ""
	@echo -e "    make logs                  Runs kubernetes logs"
	@echo -e ""
	@echo -e "    make deploy                Deploy micro-service to kubernetes"
	@echo -e ""
	@echo -e "    make restart               Restart all pods of a deploy"
	@echo -e ""
	@echo -e "    make health-check          Get health api (health/ready)"
	@echo -e ""
	@echo -e "    make metrics               Get pod metrics"
	@echo -e ""
	@echo -e "    make envs                  Get micro-services environments"
	@echo -e ""
	@echo -e "    make current-log-level     Get current log level"
	@echo -e ""
	@echo -e "    make set-log-level         Set new log level LOG_LEVEL=(ALL | TRACE | DEBUG | INFO | WARN | ERROR | OFF)"
	@echo -e ""
	@echo -e "    make restore-log-level     Restore default log level"
	@echo -e ""
	@echo -e "    make ingress-logs          Shows ingress access logs"
	@echo -e ""
	@echo -e "    make latest-logs           Runs kubernetes logs latest 200 lines"
	@echo -e ""
	@echo -e "    make formated-logs         Runs kubernetes logs formated"
	@echo -e ""
	@echo -e "    make shell                 Runs kubernetes shell"
	@echo -e ""
	@echo -e "    make delete-pod            Delete current pod"
	@echo -e ""
	@echo -e "    make debug                 Runs telepresence for micro-service"
	@echo -e ""
	@echo -e "    make image                 Builds docker images (microservice && migration)"
	@echo -e ""
	@echo -e "    make login-ecr             Logins to ECR (docker registry)"
	@echo -e ""
	@echo -e "    make db-secrets            Gets database secrets for micro-service"
	@echo -e ""
	@echo -e "    make db-logs               Gets logs from schema"
	@echo -e ""
	@echo -e "    make check-schema          Check if schema runs succeeded"
	@echo -e ""
	@echo -e "    make list-topics           List kafka topics"
	@echo -e ""
	@echo -e "    make run-pipeline          Run pipeline"
	@echo -e ""
	@echo -e "    make pipeline-logs         Pipeline output"
	@echo -e ""
	@echo -e "    make build-logs            Pipeline build output logs"
	@echo -e ""
	@echo -e "    make deploy-logs           Pipeline deploy output logs"
	@echo -e ""
	@echo -e "    make ssh-node              Login to VM node"
	@echo -e ""
	@echo -e "    make run-oracle            Runs oracle 19.3.0-se2 docker"
	@echo -e ""
	@echo -e "    make run-migration         Runs migration docker"
	@echo -e ""
	@echo -e "    make fix-migration         Runs migration container on k8s cluster"
	@echo -e ""
	@echo -e "    make sql-to-json           Runs sqlTojson tool."
	@echo -e ""
	@echo -e "    make local-env-gen         Parse Dockerfile and write values on set-env.sh"
	@echo -e ""
	@echo -e "    make update-db             Runs the command flywayMigrate on Postgres"
	@echo -e ""
	@echo -e "    make db-scripts            Build Postgres and Oracle scripts, execute: make db-scripts v=@VERSION, replace the param @VERSION with version"
	@echo -e ""