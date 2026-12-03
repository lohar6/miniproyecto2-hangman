@echo off
rem Ejecuta las pruebas automatizadas del proyecto.
cd /d "%~dp0"
call mvnw.cmd test
pause
