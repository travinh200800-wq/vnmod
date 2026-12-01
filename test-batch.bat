@echo off
chcp 65001 >nul
cd /d "%~dp0"

if not "%~1"=="" (
    powershell -NoProfile -ExecutionPolicy Bypass -File "tools\batch-tester\batch-test.ps1" %*
    exit /b %errorlevel%
)

echo ==================================================
echo   VNMOD - TRINH TEST MOD MINECRAFT HANG LOAT
echo ==================================================
echo   [1] Test tat ca 50 phien ban (Fabric + NeoForge + Forge)
echo   [2] Test nhanh cac moc dai dien (1.21.1, 1.21.4, 1.21.8, 1.21.11, 26.1.2, 26.3)
echo   [3] Test rieng tat ca Fabric (17 ban)
echo   [4] Test rieng tat ca NeoForge (17 ban)
echo   [5] Test rieng tat ca Forge (16 ban)
echo   [6] Nhap phien ban tuy chon (vd: 1.21.11)
echo.
set /p choice="Chon che do (1-6): "

if "%choice%"=="1" (
    powershell -NoProfile -ExecutionPolicy Bypass -File "tools\batch-tester\batch-test.ps1" -Parallel 3 -OpenReport
) else if "%choice%"=="2" (
    powershell -NoProfile -ExecutionPolicy Bypass -File "tools\batch-tester\batch-test.ps1" -Versions 1.21.1,1.21.4,1.21.8,1.21.11,26.1.2,26.3 -Parallel 3 -OpenReport
) else if "%choice%"=="3" (
    powershell -NoProfile -ExecutionPolicy Bypass -File "tools\batch-tester\batch-test.ps1" -Loaders fabric -Parallel 3 -OpenReport
) else if "%choice%"=="4" (
    powershell -NoProfile -ExecutionPolicy Bypass -File "tools\batch-tester\batch-test.ps1" -Loaders neoforge -Parallel 3 -OpenReport
) else if "%choice%"=="5" (
    powershell -NoProfile -ExecutionPolicy Bypass -File "tools\batch-tester\batch-test.ps1" -Loaders forge -Parallel 3 -OpenReport
) else if "%choice%"=="6" (
    set /p mcvers="Nhap cac MC version cach nhau boi dau phay (vd: 1.21.1,1.21.11): "
    powershell -NoProfile -ExecutionPolicy Bypass -File "tools\batch-tester\batch-test.ps1" -Versions %mcvers% -Parallel 3 -OpenReport
) else (
    echo Lua chon khong hop le.
    exit /b 1
)
