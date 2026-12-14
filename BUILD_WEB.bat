@echo off
setlocal
cd /d "%~dp0"
echo Building the React front end...
pushd web
call npm install || goto :fail
call npm run build || goto :fail
popd
echo Building the Spring Boot API...
pushd api
call mvn package || goto :fail
popd
echo.
echo Done. Start the app with RUN_WEB.bat
pause
exit /b 0

:fail
echo.
echo Build failed. Check the messages above.
pause
exit /b 1
