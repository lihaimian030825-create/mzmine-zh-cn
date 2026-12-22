@echo off
setlocal DisableDelayedExpansion
set "ROOT=%~dp0."
if not "%~1"=="" set "ROOT=%~f1"
if not exist "%ROOT%\mzmine.exe" goto :missing
if not exist "%ROOT%\runtime\bin\java.exe" goto :missing
"%ROOT%\runtime\bin\java.exe" -cp "%~dp0zh-ui.jar" zh.Install "%ROOT%"
set "RESULT=%ERRORLEVEL%"
if not defined MZMINE_ZH_TEST pause
exit /b %RESULT%
:missing
echo Drag the official mzmine 4.12.1 Windows portable folder onto Install.cmd.
if not defined MZMINE_ZH_TEST pause
exit /b 1
