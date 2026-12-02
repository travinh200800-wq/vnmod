
@echo off
chcp 65001 >nul
title VNMOD - Upload Source

cd /d "%~dp0"

echo ================================
echo       VNMOD SOURCE UPLOAD
echo ================================

echo [1/4] Config .gitignore...

if not exist .gitignore type nul > .gitignore

findstr /x /c:"build/" .gitignore >nul || echo build/>>.gitignore
findstr /x /c:"**/build/" .gitignore >nul || echo **/build/>>.gitignore

echo [2/4] Add source...
git.exe add .
if errorlevel 1 goto error

echo [3/4] Commit...
git.exe diff --cached --quiet
if not errorlevel 1 goto push

git.exe commit -m "Update source"
if errorlevel 1 goto error

:push
echo [4/4] Upload to GitHub...
git.exe push --force origin main
if errorlevel 1 goto error

echo.
echo =================================
echo       UPLOAD SUCCESS!
echo =================================
pause
exit /b 0

:error
echo.
echo UPLOAD FAILED!
pause
exit /b 1
