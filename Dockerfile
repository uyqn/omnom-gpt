FROM node:26.15.0-slim AS client
WORKDIR /client
RUN npm install -g corepack@0.37.0 && corepack enable
COPY client/package.json client/pnpm-lock.yaml client/pnpm-workspace.yaml ./
RUN pnpm install --frozen-lockfile
COPY client/ .
RUN pnpm build

FROM eclipse-temurin:25_36-jdk AS server
WORKDIR /server
COPY server/gradle gradle/
COPY server/gradlew server/settings.gradle.kts server/build.gradle.kts ./
RUN ./gradlew dependencies -q --no-daemon > /dev/null
COPY server/src/ src/
COPY --from=client /client/dist src/main/resources/META-INF/resources/
RUN ./gradlew build -x test --no-daemon

FROM eclipse-temurin:25_36-jre
WORKDIR /app
COPY --from=server /server/build/quarkus-app ./
USER 185
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-Djava.util.logging.manager=org.jboss.logmanager.LogManager", "-jar", "quarkus-run.jar"]
