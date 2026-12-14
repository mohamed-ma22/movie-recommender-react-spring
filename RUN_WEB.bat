@echo off
setlocal
cd /d "%~dp0"
set "JAR=api\target\movie-mining-api.jar"
if not exist "%JAR%" (
  echo.
  echo The API jar was not found: %JAR%
  echo Build it first:
  echo    cd web  ^&^&  npm install  ^&^&  npm run build
  echo    cd ..\api  ^&^&  mvn package
  echo.
  pause
  exit /b 1
)
echo Starting Movie Mining on http://localhost:8080 ...
echo Keep this window open while you use the app.
start "" http://localhost:8080
java -jar "%JAR%"
pause
