@echo off
setlocal enabledelayedexpansion

REM Настройки
set PG_PATH=C:\Program Files\PostgreSQL\14\bin
set BACKUP_DIR=C:\Users\MagicBook\Desktop\practice_db\backup\full
set LOG_FILE=C:\Users\MagicBook\Desktop\practice_db\backup\backup.log
set DATE=%date:~6,4%-%date:~3,2%-%date:~0,2%
set TIME=%time:~0,2%-%time:~3,2%

REM Создание бэкапа
"%PG_PATH%\pg_dump.exe" -h localhost -p 5432 -U postgres -Fc -v -f "%BACKUP_DIR%\practice_db_full_%DATE%_%TIME%.backup" practice_db >> "%LOG_FILE%" 2>&1

REM Удаление старых бэкапов (старше 7 дней)
forfiles /p "%BACKUP_DIR%" /m *.backup /d -7 /c "cmd /c echo Удаление @path && del @path" >> "%LOG_FILE%" 2>&1

REM Проверка свободного места
for /f "usebackq" %%a in (`powershell -Command "Get-PSDrive C | Select-Object -ExpandProperty Free"`) do set FREE_SPACE=%%a
set FREE_SPACE_GB=%FREE_SPACE:~0,-9%

if %FREE_SPACE_GB% LSS 2 (
    echo ВНИМАНИЕ: Осталось меньше 2ГБ свободного места! >> "%LOG_FILE%"
)

echo Полный бэкап завершен: %DATE% %TIME% >> "%LOG_FILE%"