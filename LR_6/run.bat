@echo off
setlocal
cd /d "%~dp0" || exit /b 1
if not exist build mkdir build
javac -encoding UTF-8 -d build Main.java || exit /b 1
java -cp build Main %*
