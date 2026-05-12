@echo off
chcp 65001 >nul
setlocal EnableDelayedExpansion
cd /d "%~dp0"

set "GIT="
if exist "C:\Program Files\Git\bin\git.exe" set "GIT=C:\Program Files\Git\bin\git.exe"
if exist "C:\Program Files (x86)\Git\bin\git.exe" set "GIT=C:\Program Files (x86)\Git\bin\git.exe"
where git >nul 2>&1
if not errorlevel 1 (
  for /f "delims=" %%g in ('where git') do set "GIT=%%g" & goto :found
)
:found
if "%GIT%"=="" (
  echo.
  echo [ERREUR] Git n'est pas installe ou pas dans le PATH.
  echo Telechargez Git for Windows : https://git-scm.com/download/win
  echo Puis rouvrez ce fichier .bat ou redemarrez le terminal.
  echo.
  pause
  exit /b 1
)

echo Utilisation de : %GIT%
echo.

if not exist ".git" (
  echo Initialisation du depot Git...
  "%GIT%" init
)

"%GIT%" remote add origin https://github.com/Moneim09/cabinet-medical-java.git 2>nul
if errorlevel 1 "%GIT%" remote set-url origin https://github.com/Moneim09/cabinet-medical-java.git

echo Ajout des fichiers...
"%GIT%" add -A
"%GIT%" status

echo.
echo Creation du commit...
"%GIT%" diff --cached --quiet
if errorlevel 1 (
  "%GIT%" -c user.name=Moneim09 -c user.email=moneim09@users.noreply.github.com commit -m "Cabinet medical JavaFX - code source"
) else (
  "%GIT%" -c user.name=Moneim09 -c user.email=moneim09@users.noreply.github.com commit --allow-empty -m "Cabinet medical JavaFX - code source"
)

echo.
echo Envoi vers GitHub (branche main)...
"%GIT%" branch -M main
"%GIT%" push -u origin main
if errorlevel 1 (
  echo.
  echo [ECHEC du push] Causes frequentes :
  echo  - Pas connecte a GitHub : utilisez un Personal Access Token comme mot de passe
  echo    https://github.com/settings/tokens  (cochez "repo")
  echo  - Ou installez GitHub Desktop et publiez depuis l'interface.
  echo.
  pause
  exit /b 1
)

echo.
echo OK - Rafraichissez la page : https://github.com/Moneim09/cabinet-medical-java
echo.
pause
