FROM eclipse-temurin:21-jdk AS build
WORKDIR /workspace
COPY . .
RUN chmod +x ./gradlew && ./gradlew --no-daemon clean bootJar -x test -x integrationTest

FROM eclipse-temurin:21-jre
RUN groupadd --system ccae && useradd --system --gid ccae --create-home ccae
WORKDIR /app
COPY --from=build /workspace/build/libs/*.jar app.jar
RUN chown ccae:ccae app.jar
USER ccae
ENV SERVER_PORT=8080 SPRING_PROFILES_ACTIVE=prod
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
