@echo off
chcp 65001 >nul
cd /d "%~dp0"

echo.
echo === Correction base medical_office (colonnes localisation) ===
echo.

set "MYSQL="
if exist "C:\xampp\mysql\bin\mysql.exe" set "MYSQL=C:\xampp\mysql\bin\mysql.exe"
if exist "D:\xampp\mysql\bin\mysql.exe" set "MYSQL=D:\xampp\mysql\bin\mysql.exe"

if "%MYSQL%"=="" (
  echo [ERREUR] mysql.exe introuvable (XAMPP habituel : C:\xampp\mysql\bin\mysql.exe^)
  echo Ouvrez phpMyAdmin, base medical_office, onglet SQL, et executez schema_upgrade_v3.sql
  pause
  exit /b 1
)

echo Utilisation de : %MYSQL%
echo.

"%MYSQL%" -u root --default-character-set=utf8mb4 medical_office < "%~dp0schema_upgrade_v3.sql"
if errorlevel 1 (
  echo.
  echo Si erreur "Access denied", essayez avec mot de passe root :
  echo   "%MYSQL%" -u root -p --default-character-set=utf8mb4 medical_office ^< schema_upgrade_v3.sql
  pause
  exit /b 1
)

echo.
echo OK. Relancez compile-and-run.bat
echo.
pause
