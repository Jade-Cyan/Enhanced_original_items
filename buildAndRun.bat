@echo off
:: Set color to Green
color 0A

cd /d "%~dp0"

echo =======================================
echo   Building SleepWalk Studio Mod...
echo =======================================

:: Check if JAVA_HOME is set. If not, remind the user.
if "%JAVA_HOME%"=="" (
    echo [WARNING] JAVA_HOME is not set. Please install JDK 17 and set JAVA_HOME.
    echo You can download it from: https://adoptium.net/
    pause
    exit /b
)

:: Run the Gradle build
call gradlew.bat clean build

if %errorlevel% neq 0 goto FAILED

echo.
echo [SUCCESS] Build completed! 
if exist "build\libs" (
    explorer "build\libs"
)

:ASK
echo.
set /p choice=Do you want to run the client? (Y/N): 
if /i "%choice%"=="Y" goto RUN
if /i "%choice%"=="N" goto END
echo Invalid input, please type Y or N.
goto ASK

:RUN
echo.
echo Starting Minecraft client...
echo.
call gradlew.bat runClient
goto END

:FAILED
echo.
echo [FAILED] Build failed! Check the error logs.

:END
echo.
pause