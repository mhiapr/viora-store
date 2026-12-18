FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /workspace
COPY . .
RUN mvn -q -DskipTests -pl db-migrator -am package

FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /workspace/db-migrator/target/db-migrator-*.jar migrator.jar
COPY --from=build /workspace/db-migrator/target/lib ./lib
ENTRYPOINT ["java", "-jar", "migrator.jar"]