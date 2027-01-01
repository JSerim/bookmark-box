# ---- 1단계: 빌드 ----
FROM eclipse-temurin:25-jdk AS build
WORKDIR /workspace

# 의존성 정보를 먼저 받아 두면, 소스만 바뀌었을 때 이 단계를 캐시로 재사용함
COPY gradlew settings.gradle build.gradle ./
COPY gradle gradle
RUN ./gradlew --no-daemon dependencies

COPY src src
RUN ./gradlew --no-daemon bootJar -x test

# ---- 2단계: 실행 ----
FROM eclipse-temurin:25-jre
WORKDIR /app

COPY --from=build /workspace/build/libs/*.jar app.jar

USER 1001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]