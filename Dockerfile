# 1. 使用官方 OpenJDK 17 作为基础镜像
FROM openjdk:17-jdk-slim

# 2. 设置工作目录（容器里的路径）
WORKDIR /app

# 3. 将本地打包好的 JAR 文件复制到容器里
COPY target/deepseek-doctor-1.0-SNAPSHOT.jar app.jar

# 4. 声明容器启动时运行的命令
ENTRYPOINT ["java","-jar","/app/app.jar"]

# 5. 暴露应用端口（比如 Spring Boot 默认的 8080）
EXPOSE 8080
