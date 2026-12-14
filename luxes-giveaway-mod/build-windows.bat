@echo off
where gradle >nul 2>nul
if %errorlevel%==0 (gradle build --no-daemon) else (
  echo Gradle is not installed. Open this folder in GitHub Codespaces, or install JDK 21 and Gradle 8.14.3.
  pause
)
