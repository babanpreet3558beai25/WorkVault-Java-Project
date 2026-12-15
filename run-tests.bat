@echo off
cd /d "%~dp0"
if not exist out mkdir out
javac -d out src\*.java
if errorlevel 1 (
  echo Compilation failed. Check that JDK is installed.
  pause
  exit /b 1
)
java -cp out WorkVaultSelfTest
pause
