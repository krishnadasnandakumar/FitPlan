# Builds and runs FitPlan in a container (used for deploying on Render)
FROM eclipse-temurin:17-jdk
WORKDIR /app
COPY backend ./backend
COPY frontend ./frontend
WORKDIR /app/backend
RUN mkdir -p out && javac -d out $(find src -name "*.java")
EXPOSE 8080
CMD ["java", "-cp", "out", "com.fitplan.Main"]
