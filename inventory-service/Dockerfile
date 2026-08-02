# --- Stage 1: Build ---
FROM gradle:jdk25 AS build
WORKDIR /home/app
COPY . .
# Change "build" to "bootJar" here:
RUN ./gradlew build -x test

# --- Stage 2: Runner ---
FROM eclipse-temurin:25-jre-alpine AS runner
WORKDIR /home/app
# Because only one JAR was generated, a simple wildcard works safely:
COPY --from=build /home/app/build/libs/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
ENV MONGO_HOST=localhost \
    MONGO_PORT=27017 \
    MONGO_DATABASE=product-db \
    MONGO_USERNAME=root \
    MONGO_PASSWORD=password \
    MONGO_AUTH_DB=admin \
    SERVER_PORT=8080


## --- Stage 1: Build ---
#FROM ibm-semeru-runtimes:open-25-jdk AS build
#WORKDIR /home/src
#COPY . /home/src
#
#ARG CI_USER=user
#ARG CI_PASS=pass
#ARG CLI_DB_VERSION=0.1.5
#ARG NAME_JAR=product-service
## Label to easy cleanup
#LABEL stage=builder name=$NAME_JAR
#
#RUN \
#    ./gradlew -Dgit.smart.username=$CI_USER -Dgit.smart.password=$CI_PASS clean build jar --no-daemon
#
## --- Stage 2: Runner ---
#FROM ibm-semeru-runtimes:open-25-jdk AS runner
#WORKDIR /app
#RUN apt-get update && \
#    apt-get -yqqf --no-install-recommends install curl && \
#    apt-get clean && \
#    rm -rf /var/lib/apt/lists/*
#
#RUN groupadd --system java \
#	&& useradd --system --home /app --gid java --shell /bin/bash java \
#	&& chown java:java /app
#
## Configure JAVA security options
#RUN sed -i 's/.*networkaddress.cache.ttl.*/networkaddress.cache.ttl=60/' $JAVA_HOME/conf/security/java.security
## Because only one JAR was generated, a simple wildcard works safely:
#CMD [ "sh", "-c", "exec java $JVM_PARAMS $APP_PARAMS -jar $NAME_JAR.jar" ]
#EXPOSE 8080
#
#USER java
#
#COPY --from=build /home/src/app/build/libs/"$NAME_JAR.jar" /app/"$NAME_JAR.jar"