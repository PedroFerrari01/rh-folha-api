# --- build ---
FROM eclipse-temurin:25-jdk AS build
WORKDIR /app
COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -q -B dependency:go-offline
COPY src src
RUN ./mvnw -q -B -DskipTests package

# --- execução ---
FROM eclipse-temurin:25-jre
RUN useradd --system --create-home app
USER app
WORKDIR /app
COPY --from=build /app/target/rh-folha-api-*.jar app.jar
EXPOSE 8080
# limita o heap à memória do container (o plano grátis do Render tem 512 MB)
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=70", "-jar", "app.jar"]
