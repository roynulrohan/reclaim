FROM eclipse-temurin:21-jdk AS build
WORKDIR /app

# Download the dependencies first so Docker can cache this layer
COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN ./mvnw -B dependency:go-offline

# The tests need PostgreSQL, so they run in CI instead
COPY src src
RUN ./mvnw -B -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
