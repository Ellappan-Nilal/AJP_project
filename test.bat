@echo off
setlocal
echo ========================================================
echo   Running DailyDiary Automated Test Suite (JUnit 5)     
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

call "%MVN_CMD%" test
pause
endlocal
