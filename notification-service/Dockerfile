# --- Stage 1: Build ---
FROM gradle:jdk25 AS build
WORKDIR /home/app
COPY . .
# Change "build" to "bootJar" here:
RUN ./gradlew build -x test

# --- Stage 2: Runner ---
FROM ibm-semeru-runtimes:open-25-jdk AS runner
WORKDIR /home/app

RUN apt-get update && apt-get install -y curl && rm -rf /var/lib/apt/lists/*

# Because only one JAR was generated, a simple wildcard works safely:
COPY --from=build /home/app/build/libs/*.jar app.jar
EXPOSE 8761

# Define default fallback options
ENV JDK_JAVA_OPTIONS="-Dspring.profiles.active=prod -Dserver.port=0" \
    SERVER_PORT=8761

# Use single quotes around the command string so the shell passes '$' literally to Spring
ENTRYPOINT ["sh", "-c", "java $JDK_JAVA_OPTIONS -Deureka.instance.instance-id=${spring.application.name}:${random.uuid} -jar app.jar"]

## Use single quotes around the command string so the shell passes '$' literally to Spring
#ENTRYPOINT ["sh", "-c", 'java $JDK_JAVA_OPTIONS -Deureka.instance.instance-id=${spring.application.name}:${random.uuid} -jar app.jar']
#ENV SERVER_PORT=8761 \
#    JVM_PARAMS="-Dspring.profiles.active=prod -Dserver.port=0 -Deureka.instance.instance-id={spring.application.name}:{$random.uuid}"
##JVM_PARAMS="-XX:+UseContainerSupport -server -XX:+UseG1GC -XX:MaxGCPauseMillis=20 -XX:+ExplicitGCInvokesConcurrent -XX:MaxInlineLevel=15 -XX:MaxRAMPercentage=90 -XX:InitiatingHeapOccupancyPercent=35 " \
##APP_PARAMS="-Djava.awt.headless=true --add-opens java.base/jdk.internal.misc=ALL-UNNAMED -Dio.netty.tryReflectionSetAccessible=true"
#
#
### --- Stage 1: Build ---
##FROM ibm-semeru-runtimes:open-25-jdk AS build
##WORKDIR /home/src
##COPY . /home/src
##
##ARG CI_USER=user
##ARG CI_PASS=pass
##ARG CLI_DB_VERSION=0.1.5
##ARG NAME_JAR=product-service
### Label to easy cleanup
##LABEL stage=builder name=$NAME_JAR
##
##RUN \
##    ./gradlew -Dgit.smart.username=$CI_USER -Dgit.smart.password=$CI_PASS clean build jar --no-daemon
##
### --- Stage 2: Runner ---
##FROM ibm-semeru-runtimes:open-25-jdk AS runner
##WORKDIR /app
##RUN apt-get update && \
##    apt-get -yqqf --no-install-recommends install curl && \
##    apt-get clean && \
##    rm -rf /var/lib/apt/lists/*
##
##RUN groupadd --system java \
##	&& useradd --system --home /app --gid java --shell /bin/bash java \
##	&& chown java:java /app
##
### Configure JAVA security options
##RUN sed -i 's/.*networkaddress.cache.ttl.*/networkaddress.cache.ttl=60/' $JAVA_HOME/conf/security/java.security
### Because only one JAR was generated, a simple wildcard works safely:
##CMD [ "sh", "-c", "exec java $JVM_PARAMS $APP_PARAMS -jar $NAME_JAR.jar" ]
##EXPOSE 8080
##
##USER java
##
##COPY --from=build /home/src/app/build/libs/"$NAME_JAR.jar" /app/"$NAME_JAR.jar"