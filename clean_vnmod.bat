@echo off
setlocal enabledelayedexpansion

echo ========================================================
echo   VNMOD CLEANUP - Xoa item ly sua dau nanh tach rieng
echo ========================================================
echo.

set COUNT=0

echo [1/3] Dang xoa file Java cu...
for %%F in (
  "src\main\java\com\condoi\vnmod\feature\spice\item\SoyMilkCupItem.java"
) do (
  if exist %%F (
    del /f /q %%F
    echo   - Da xoa: %%~F
    set /a COUNT+=1
  )
)

echo [2/3] Dang xoa assets cu cua hot_soy_milk_cup va cold_soy_milk_cup...
for %%F in (
  "src\main\resources\assets\vnmod\items\hot_soy_milk_cup.json"
  "src\main\resources\assets\vnmod\items\cold_soy_milk_cup.json"
  "src\main\resources\assets\vnmod\models\item\hot_soy_milk_cup.json"
  "src\main\resources\assets\vnmod\models\item\hot_soy_milk_cup_3d.json"
  "src\main\resources\assets\vnmod\models\item\cold_soy_milk_cup.json"
  "src\main\resources\assets\vnmod\models\item\cold_soy_milk_cup_3d.json"
  "src\main\resources\assets\vnmod\textures\block\soy_milk_ice.png"
  "src\main\resources\assets\vnmod\textures\block\soy_milk_steam.png"
) do (
  if exist %%F (
    del /f /q %%F
    echo   - Da xoa: %%~F
    set /a COUNT+=1
  )
)

echo [3/3] Dang xoa cache resources cu trong versions\26.3-fabric\build...
if exist "versions\26.3-fabric\build\resources" (
  rmdir /s /q "versions\26.3-fabric\build\resources"
  echo   - Da xoa cache: versions\26.3-fabric\build\resources
)

echo.
echo ========================================================
echo   HOAN TAT. Da don sach !COUNT! file thua.
echo   Giai nen patch xong la chay :26.3-fabric:runClient ngay.
echo ========================================================
pause