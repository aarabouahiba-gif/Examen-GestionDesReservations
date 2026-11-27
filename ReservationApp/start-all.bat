@echo off
cd /d "%~dp0"
where javac >nul 2>nul
if errorlevel 1 (
  echo ERREUR : le JDK n'est pas installe ou n'est pas dans le PATH ^(javac introuvable^).
  pause
  exit /b 1
)
if not exist lib\h2*.jar (
  echo ERREUR : placez le fichier h2-2.x.x.jar dans le dossier lib.
  pause
  exit /b 1
)
if not exist out mkdir out
javac -encoding UTF-8 -cp "lib/*" -d out src\*.java
if errorlevel 1 (
  echo ERREUR de compilation.
  pause
  exit /b 1
)
start "Serveur" cmd /k java -cp "out;lib/*" ReservationServer
timeout /t 5 /nobreak >nul
java -cp "out;lib/*" LoginFrame
