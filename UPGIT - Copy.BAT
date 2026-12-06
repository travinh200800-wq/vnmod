@echo off
chcp 65001 >nul
echo Dang don dep file thua va sua duong dan texture cho VNMOD...

:: 1. Xoa cong thuc ban che tao cu (chili_sauce_mix, com_tam_suon_bi_cha)
for %%F in (
  "src\main\resources\data\vnmod\recipe\chili_sauce_mix.json"
  "src\main\resources-1_21\data\vnmod\recipe\chili_sauce_mix.json"
  "src\main\resources\data\vnmod\recipe\com_tam_suon_bi_cha.json"
  "src\main\resources-1_21\data\vnmod\recipe\com_tam_suon_bi_cha.json"
) do (
  if exist %%F del /f /q %%F
)

:: 2. Xoa item, model, texture thua cua chili_sauce_mix va model dia cu
for %%F in (
  "src\main\resources\assets\vnmod\items\chili_sauce_mix.json"
  "src\main\resources\assets\vnmod\models\item\chili_sauce_mix.json"
  "src\main\resources\assets\vnmod\models\item\chili_sauce_mix_3d.json"
  "src\main\resources-1_21_1\assets\vnmod\models\item\chili_sauce_mix.json"
  "src\main\resources\assets\vnmod\textures\block\chili_sauce_mix.png"
  "src\main\resources\assets\vnmod\models\block\plastic_plate_rice.json"
  "src\main\resources\assets\vnmod\models\block\plastic_plate_ribs.json"
  "src\main\resources\assets\vnmod\models\block\plastic_plate_bi.json"
  "src\main\resources\assets\vnmod\models\block\plastic_plate_cha.json"
) do (
  if exist %%F del /f /q %%F
)

:: 3. Sua 3 ten texture bi thieu trong model Dia Com Tam
powershell -NoProfile -Command ^
  "$files = @('src\main\resources\assets\vnmod\models\block\plate_rice.json','src\main\resources\assets\vnmod\models\block\plate_bi.json','src\main\resources\assets\vnmod\models\block\plate_cha.json','src\main\resources\assets\vnmod\models\item\com_tam_suon_bi_cha_3d.json');" ^
  "foreach ($f in $files) { if (Test-Path $f) { $c = Get-Content $f -Raw; $c = $c.Replace('vnmod:block/broken_rice','vnmod:block/cooked_broken_rice').Replace('vnmod:block/bi_heo','vnmod:block/com_tam_bi').Replace('vnmod:block/steamed_egg_meatloaf','vnmod:block/egg_meatloaf_body'); Set-Content $f $c -NoNewline -Encoding UTF8 } }"

echo Hoan tat don dep du an. Ban co the chay lai runClient ngay bay gio.
pause