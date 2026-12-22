@echo off
REM Requires JDK 17, Android SDK, and Gradle 8.9 on PATH.
gradle assembleDebug
if errorlevel 1 exit /b %errorlevel%
echo APK: app\build\outputs\apk\debug\app-debug.apk
