# syntax=docker/dockerfile:1
# ========== 构建阶段 ==========
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# 可配置的 Maven 镜像源（默认阿里云；传空字符串则使用 Maven Central）
ARG MAVEN_MIRROR_URL=https://maven.aliyun.com/repository/public
RUN if [ -n "$MAVEN_MIRROR_URL" ]; then \
      mkdir -p /root/.m2 && \
      printf '<settings><mirrors><mirror><id>custom-mirror</id><mirrorOf>*</mirrorOf><url>%s</url></mirror></mirrors></settings>' \
        "$MAVEN_MIRROR_URL" > /root/.m2/settings.xml; \
    fi

# 先解析依赖以利用构建缓存（失败不阻塞，真正的解析发生在 package 阶段）
COPY pom.xml ./
RUN mvn -B -q -Dmaven.test.skip=true dependency:resolve || true

COPY src ./src
RUN mvn -B -q -Dmaven.test.skip=true package

# ========== 运行阶段 ==========
FROM eclipse-temurin:21-jre
WORKDIR /app
ENV TZ=Asia/Shanghai

# 非 root 用户运行；预建上传目录（对应 APP_UPLOAD_DIR=/data/uploads）
RUN groupadd -r app && useradd -r -g app app \
    && mkdir -p /data/uploads \
    && chown -R app:app /app /data

COPY --from=build /app/target/pixel-blog-backend-0.1.0.jar app.jar
USER app
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
