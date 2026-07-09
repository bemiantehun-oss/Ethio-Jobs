FROM maven:3.10.1-eclipse-temurin-17 as build
WORKDIR /workspace
COPY ./backend/INSA\ individual/pom.xml ./
COPY ./backend/INSA\ individual/src ./src
RUN mvn -B -f pom.xml -DskipTests package

FROM eclipse-temurin:17-jdk-focal
WORKDIR /app
COPY --from=build /workspace/target/ethiojobs-connect-0.0.1-SNAPSHOT.jar app.jar
ENV JAVA_OPTS="-Xms256m -Xmx512m"
EXPOSE 8081
ENTRYPOINT ["sh","-c","java $JAVA_OPTS -jar /app/app.jar"]
