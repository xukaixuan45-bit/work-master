@echo off
echo 正在启动Spring Boot后端服务...
cd /d "D:\project\jiuhuwuyou\work\backend"

REM 使用Maven Wrapper启动Spring Boot应用
if exist "mvnw.cmd" (
    echo 使用Maven Wrapper启动...
    mvnw.cmd spring-boot:run
) else (
    echo Maven Wrapper未找到，尝试使用Maven...
    if exist "pom.xml" (
        REM 使用Java直接运行编译后的JAR
        echo 请先安装Maven或使用IDE启动Spring Boot应用
        echo 或者直接运行: java -jar target/mobile-app-backend-0.0.1-SNAPSHOT.jar
    ) else (
        echo 未找到pom.xml文件
    )
)

pause