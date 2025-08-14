FROM openjdk:17-alpine
EXPOSE 8080
RUN mkdir /app
COPY target/*.jar /app/spring-boot-application.jar
ENTRYPOINT ["java","-jar","-Djava.security.egd=file:/dev/./urandom","/app/spring-boot-application.jar"]
