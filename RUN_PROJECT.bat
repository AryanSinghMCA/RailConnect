@echo off
setlocal
cd /d "%~dp0"
title RailConnect - Railway Reservation System
cls
echo ==================================================
echo       RAILCONNECT - INTELLIGENT RAILWAY SYSTEM
echo ==================================================
echo.
where javac >nul 2>nul
if errorlevel 1 (
 echo JDK NOT FOUND. Install JDK 17 or newer from https://adoptium.net/
 echo Then reopen this file.
 pause
 exit /b 1
)
if not exist out mkdir out
if exist out\railway rmdir /s /q out\railway
echo [1/2] Compiling project...
javac -encoding UTF-8 -d out src\railway\*.java
if errorlevel 1 (
 echo.
 echo BUILD FAILED - see compiler message above.
 pause
 exit /b 1
)
echo [2/2] Starting RailConnect...
java -cp out railway.Main
if errorlevel 1 (
 echo.
 echo APP CLOSED WITH AN ERROR.
 pause
 exit /b 1
)
endlocal
