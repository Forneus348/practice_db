# Создаем новый batch файл
$batContent = @'
@echo off
chcp 65001 > nul
echo ========================================
echo ЗАПУСК ИНКРЕМЕНТНОГО БЭКАПА PostgreSQL
echo ========================================
echo.

powershell -ExecutionPolicy Bypass -File "C:\Users\MagicBook\Desktop\practice_db\backup\scripts\incremental_backup.ps1"

echo.
echo ========================================
echo Нажмите любую клавишу для выхода...
pause > nul
'@

[System.IO.File]::WriteAllText("C:\Users\MagicBook\Desktop\practice_db\backup\scripts\incremental_backup.bat", $batContent, [System.Text.UTF8Encoding]::new($false))