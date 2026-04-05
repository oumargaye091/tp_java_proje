@echo off
cd /d "%~dp0"
echo Demarrage de l'application avec le JDK local...
.\jdk\jdk-21.0.2+13\bin\java.exe -cp "out;lib\sqlite-jdbc.jar" main.Main
pause
