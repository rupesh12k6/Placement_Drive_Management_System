FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
RUN mkdir -p uploads/resumes
COPY target/*.jar app.jar
EXPOSE 10000
ENTRYPOINT ["java", "-jar", "app.jar"]
