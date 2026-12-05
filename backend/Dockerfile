FROM maven:3.9.11-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml ./
COPY src ./src
RUN mvn -B -ntp -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /build/target/judgeit-backend-0.1.0-SNAPSHOT.jar /app/judgeit.jar
USER 10001:10001
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app/judgeit.jar"]
