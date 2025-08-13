# Usa una imágen base del OpenJDK 17
FROM openjdk:17-jdk-alpine

# Crear un nuevo usuario para ejecutar los microservicios
RUN addgroup -S spring && adduser -S spring -G spring

# El nuevo usuario
USER spring:spring

# Copiar el ejecuatble '.jar'
ARG JAR_FILE=build/libs/*.jar
COPY ${JAR_FILE} app.jar

# Crear un nuevo usuario para ejecutar los microservicios
ENTRYPOINT ["java","-jar","/app.jar"]
