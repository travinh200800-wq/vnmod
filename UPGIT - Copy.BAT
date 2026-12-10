@echo off
for %%R in (marinated_buffalo_meat.json marinated_buffalo_meat_chili_salt.json) do (
  if exist "src\main\resources\data\vnmod\recipe\%%R" del /f /q "src\main\resources\data\vnmod\recipe\%%R"
  if exist "src\main\resources-1_21\data\vnmod\recipe\%%R" del /f /q "src\main\resources-1_21\data\vnmod\recipe\%%R"
  if exist "src\main\resources-legacy\data\vnmod\recipe\%%R" del /f /q "src\main\resources-legacy\data\vnmod\recipe\%%R"
)
echo Da xoa cong thuc uop thit trau trong ban che tao!
pause