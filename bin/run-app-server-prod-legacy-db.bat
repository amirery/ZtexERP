@echo off
echo.
echo [信息] 使用 prod 配置启动 app-server，并临时开启 TLS 1.0/1.1 兼容老版 SQL Server。
echo.

%~d0
cd %~dp0
cd ..

set "LEGACY_TLS_OPTS=-Dspring.profiles.active=prod -Djdk.tls.client.protocols=TLSv1,TLSv1.1,TLSv1.2 -Djava.security.properties=%CD%\bin\java.security.sqlserver2008r2"

call mvn -pl app-server spring-boot:run -Dspring-boot.run.jvmArguments="%LEGACY_TLS_OPTS%"

pause
