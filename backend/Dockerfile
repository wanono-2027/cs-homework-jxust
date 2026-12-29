# ============================================================
# 后端服务镜像：多阶段构建（Maven 编译 + JRE 运行）
# ============================================================
FROM maven:3.9-eclipse-temurin-23 AS build
WORKDIR /build
COPY maven-settings.xml /root/.m2/settings.xml
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q -DskipTests package

FROM eclipse-temurin:23-jre
WORKDIR /app
ENV TZ=Asia/Shanghai \
    SERVER_PORT=8080
COPY --from=build /build/target/*.jar app.jar
RUN mkdir -p /app/uploads
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
