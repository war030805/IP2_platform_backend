FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /app
COPY . .
RUN ./gradlew clean bootJar -x test

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/build/libs/*.jar app.jar
EXPOSE 8082

ENV SPRING_DATASOURCE_URL=jdbc:postgresql://database-pg.pefki.xyz:5432/groep9
ENV SPRING_DATASOURCE_USERNAME=gebruiker9
ENV SPRING_DATASOURCE_PASSWORD=Passw0rd9

ENTRYPOINT ["java","-jar","app.jar"]