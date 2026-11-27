@echo off
cd /d "%~dp0"
java -cp "out;lib/*" ReservationServer
pause
