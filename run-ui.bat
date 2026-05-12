@echo off
setlocal EnableDelayedExpansion
cd /d "%~dp0"

if "%JAVA_HOME%"=="" (
  if exist "%LOCALAPPDATA%\JavaSetup\jdk-21.0.11+10\bin\java.exe" set "JAVA_HOME=%LOCALAPPDATA%\JavaSetup\jdk-21.0.11+10"
)
if exist "%JAVA_HOME%\bin\java.exe" set "PATH=%JAVA_HOME%\bin;%PATH%"

set OUT=bin
if not exist "%OUT%" mkdir "%OUT%"
if not exist "%OUT%\ui" mkdir "%OUT%\ui"

set JDBC=
for %%j in (lib\*.jar) do set JDBC=!JDBC!;%%j

dir /b lib\*.jar >nul 2>&1
if errorlevel 1 (
  echo Add mysql-connector-j.jar to lib\
  exit /b 1
)

dir /b lib\javafx\javafx-base-*-win.jar >nul 2>&1
if errorlevel 1 (
  echo JavaFX missing in lib\javafx\ ^(need javafx-base, controls, fxml, graphics *-win.jar for Windows^).
  exit /b 1
)

set "MP=lib\javafx"
set "NATIVE=lib\javafx\bin"
javac -encoding UTF-8 -d "%OUT%" --module-path "%MP%" --add-modules javafx.controls,javafx.fxml,javafx.graphics -cp "!JDBC!" ^
  src\model\*.java src\utils\*.java src\services\*.java src\Main.java src\ui\*.java
if errorlevel 1 exit /b 1

xcopy /Y /Q src\ui\*.fxml "%OUT%\ui\" >nul
xcopy /Y /Q src\ui\*.css "%OUT%\ui\" >nul

java -Djava.library.path="%NATIVE%" --module-path "%MP%" --add-modules javafx.controls,javafx.fxml,javafx.graphics -cp "%OUT%;!JDBC!" Main
exit /b %ERRORLEVEL%
