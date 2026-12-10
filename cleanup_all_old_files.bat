@echo off
echo Dang don file anh cay chuoi cu va cache resources...

for %%T in (banana_leaves.png banana_bunch_green.png banana_bunch_ripe.png) do (
  if exist "src\main\resources\assets\vnmod\textures\block\%%T" del /f /q "src\main\resources\assets\vnmod\textures\block\%%T"
)

if exist "build\resources" rmdir /s /q "build\resources"
if exist "versions\26.3-fabric\build\resources" rmdir /s /q "versions\26.3-fabric\build\resources"

echo Da don xong! Giai nen ban va v48 roi chay lai :26.3-fabric:runClient.
pause