@echo off
REM Compile and run the A2 theme park demonstration.
REM Windows cmd does not expand "src\*.java", so the build and run are done by
REM PowerShell scripts that also locate a JDK on this machine.

powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0scripts\run.ps1"
echo.
pause
