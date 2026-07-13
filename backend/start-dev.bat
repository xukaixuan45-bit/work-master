@echo off
echo ===================================
echo 启动后端服务 - 开发环境 (H2数据库)
echo ===================================
echo.
echo 当前目录: %cd%
echo 使用H2内存数据库，无需配置MySQL
echo.
echo H2控制台将在以下地址可用:
echo http://localhost:8081/h2-console
echo.
echo JDBC URL: jdbc:h2:mem:testdb
echo 用户名: sa
echo 密码: password
echo.
echo ===================================
echo.

cd /d "%~dp0"
call mvn clean compile
if %errorlevel% neq 0 (
    echo 编译失败！请检查代码错误。
    pause
    exit /b 1
)

echo 启动Spring Boot应用...
call mvn spring-boot:run -Dspring-boot.run.profiles=dev

pause