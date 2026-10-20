
@echo off
setlocal
echo ========================================================
echo   Starting DailyDiary - Personal Digital Diary System   
echo ========================================================
echo.

set "MVN_CMD=mvn"
where mvn >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    if exist "%USERPROFILE%\Downloads\apache-maven-3.9.16\bin\mvn.cmd" (
        set "MVN_CMD=%USERPROFILE%\Downloads\apache-maven-3.9.16\bin\mvn.cmd"
    ) else if exist "C:\netbeans17\java\maven\bin\mvn.cmd" (
        set "MVN_CMD=C:\netbeans17\java\maven\bin\mvn.cmd"
    )
)

echo Compiling and executing via Maven...
call "%MVN_CMD%" compile exec:java
if %ERRORLEVEL% NEQ 0 (
    echo.
    echo [ERROR] Application failed to launch.
    echo Please ensure MySQL is running and credentials in hibernate.cfg.xml are correct.
)
pause
endlocal
