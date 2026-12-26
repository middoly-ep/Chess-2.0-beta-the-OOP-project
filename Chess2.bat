@echo off
setlocal
cd /d "%~dp0"

if not exist "bin\core\Main.class" (
    echo Thieu file bin\core\Main.class. Hay copy ca thu muc bin va src/assets.
    pause
    exit /b 1
)

if not exist "bin\assets" (
    echo Thieu thu muc bin\assets.
    pause
    exit /b 1
)

set "JAVA_CMD="

if defined JAVA_HOME (
    if exist "%JAVA_HOME%\bin\javaw.exe" set "JAVA_CMD=%JAVA_HOME%\bin\javaw.exe"
)

if not defined JAVA_CMD (
    where javaw.exe >nul 2>&1
    if not errorlevel 1 set "JAVA_CMD=javaw.exe"
)

if not defined JAVA_CMD (
    echo Khong tim thay Java Runtime Environment.
    echo Hay cai Java 8 hoac moi hon, sau do chay lai file nay.
    pause
    exit /b 1
)

start "" "%JAVA_CMD%" -cp "%~dp0bin" core.Main
