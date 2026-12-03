@echo off
rem Ejecuta el juego con el Maven Wrapper incluido en el proyecto.
cd /d "%~dp0"
call mvnw.cmd javafx:run
if errorlevel 1 pause
