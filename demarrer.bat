@echo off
chcp 65001 >nul
cd /d "%~dp0"

if exist "%~dp0mvnw.cmd" (
  echo Demarrage Spring Boot (Maven Wrapper) sur http://localhost:8056 ...
  call "%~dp0mvnw.cmd" spring-boot:run
  pause
  exit /b %ERRORLEVEL%
)

where mvn >nul 2>nul
if errorlevel 1 (
  echo Maven introuvable. Utilisez mvnw.cmd dans ce dossier : call mvnw.cmd spring-boot:run
  pause
  exit /b 1
)

echo Demarrage Spring Boot sur http://localhost:8056 ...
mvn spring-boot:run
pause
