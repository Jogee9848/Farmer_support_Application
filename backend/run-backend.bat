@echo off
cd /d %~dp0
echo Starting Spring Boot backend on http://localhost:8080 ...
echo (If this fails with "Port 8080 already in use", close any other backend window first.)
call mvn spring-boot:run
pause
