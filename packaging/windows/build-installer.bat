@echo off
setlocal
cd /d "%~dp0\..\.."
set "ROOT=%CD%"
set "APP_NAME=PharmacyStock"
set "MAIN_JAR=Pharmacy_Expiry_and_Stock_Alert_System.jar"
set "APP_IMAGE=%ROOT%\build\windows-app\%APP_NAME%"
set "INSTALLER_DIR=%ROOT%\dist-installer"

echo.
echo ==========================================
echo   PharmacyStock Windows Installer Builder
echo ==========================================
echo.

set "ANT_CMD="
where ant >nul 2>nul
if not errorlevel 1 set "ANT_CMD=ant"

if not defined ANT_CMD if defined ANT_HOME if exist "%ANT_HOME%\\bin\\ant.bat" set "ANT_CMD=%ANT_HOME%\\bin\\ant.bat"

if not defined ANT_CMD (
  for %%N in ("%ProgramFiles%\\NetBeans*" "%ProgramFiles(x86)%\\NetBeans*") do (
    if exist "%%~N\\netbeans\\extide\\ant\\bin\\ant.bat" set "ANT_CMD=%%~N\\netbeans\\extide\\ant\\bin\\ant.bat"
    if not defined ANT_CMD if exist "%%~N\\netbeans\\java\\ant\\bin\\ant.bat" set "ANT_CMD=%%~N\\netbeans\\java\\ant\\bin\\ant.bat"
  )
)

if not defined ANT_CMD (
  echo ERROR: Apache Ant was not found.
  echo Open NetBeans and check Tools ^> Options ^> Java ^> Ant, or install Apache Ant.
  echo Then add Ant's bin folder to PATH and run this script again.
  pause
  exit /b 1
)

where jpackage >nul 2>nul
if errorlevel 1 (
  echo ERROR: jpackage was not found. Install a full JDK 26 and add its bin folder to PATH.
  pause
  exit /b 1
)

where ISCC.exe >nul 2>nul
if errorlevel 1 (
  echo ERROR: Inno Setup compiler ISCC.exe was not found.
  echo Install Inno Setup 6, then run this file again.
  pause
  exit /b 1
)

echo [1/3] Building the NetBeans application...
call "%ANT_CMD%" clean jar
if errorlevel 1 (
  echo ERROR: NetBeans Ant build failed.
  pause
  exit /b 1
)

if not exist "%ROOT%\dist\%MAIN_JAR%" (
  echo ERROR: Expected JAR was not created: dist\%MAIN_JAR%
  pause
  exit /b 1
)

if not exist "%ROOT%\dist\lib" (
  echo ERROR: dist\lib is missing. Check the NetBeans project Libraries and build output.
  pause
  exit /b 1
)

echo [2/3] Packaging the application with its own Java runtime...
if exist "%ROOT%\build\windows-app" rmdir /s /q "%ROOT%\build\windows-app"
mkdir "%ROOT%\build\windows-app"
jpackage ^
  --type app-image ^
  --name "%APP_NAME%" ^
  --input "%ROOT%\dist" ^
  --main-jar "%MAIN_JAR%" ^
  --main-class main.Main ^
  --dest "%ROOT%\build\windows-app" ^
  --app-version 1.0.0 ^
  --vendor "PharmacyStock" ^
  --icon "%ROOT%\packaging\windows\favicon.ico" ^
  --description "Pharmacy inventory, sales and stock management"
if errorlevel 1 (
  echo ERROR: jpackage could not create the application image.
  pause
  exit /b 1
)

if not exist "%APP_IMAGE%\PharmacyStock.exe" (
  echo ERROR: PharmacyStock.exe was not found in the packaged application.
  pause
  exit /b 1
)

echo [3/3] Creating the Windows setup wizard...
if not exist "%INSTALLER_DIR%" mkdir "%INSTALLER_DIR%"
ISCC.exe /DAppSource="%APP_IMAGE%" /DOutputFolder="%INSTALLER_DIR%" "%ROOT%\packaging\windows\PharmacyStock.iss"
if errorlevel 1 (
  echo ERROR: Inno Setup could not create the installer.
  pause
  exit /b 1
)

echo.
echo SUCCESS!
echo Installer: %INSTALLER_DIR%\PharmacyStock-Setup.exe
echo.
pause
