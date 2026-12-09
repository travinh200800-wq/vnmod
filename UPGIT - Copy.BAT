@echo off
chcp 65001 >nul
echo Dang xoa cac file models/item bi trung trong resources-1_21_1...

set "DUP=src\main\resources-1_21_1\assets\vnmod\models\item"

for %%F in (
  artisan_workbench.json
  com_tam_cabinet.json
  fruit_stand.json
  sauce_barrel_rack.json
  spice_stall.json
  tea_stall_counter.json
  peeler_knife.json
  peeled_green_mango.json
  peeled_ripe_mango.json
  sliced_green_mango.json
  sliced_ripe_mango.json
  shredded_green_mango.json
  shredded_ripe_mango.json
) do (
  if exist "%DUP%\%%F" (
    del /f /q "%DUP%\%%F"
    echo Da xoa ban trung: %%F
  )
)

echo Hoan tat. Hay chay lai chiseledBuild.
pause