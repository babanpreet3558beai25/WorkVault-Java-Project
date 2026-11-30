@echo off
cd /d "%~dp0"
if not exist out mkdir out
javac -d out src\*.java
if errorlevel 1 (
  echo Compile failed. Check that the JDK is installed ^(javac -version^).
  pause
  exit /b 1
)
java -cp out WebServer
pause
