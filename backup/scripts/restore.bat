@echo off
setlocal enabledelayedexpansion

echo ========================================
echo СКРИПТ ВОССТАНОВЛЕНИЯ PostgreSQL
echo ========================================

set /p BACKUP_FILE=Введите путь к файлу полного бэкапа: 
set /p RESTORE_TIME=Введите время восстановления (YYYY-MM-DD HH:MM:SS) или нажмите Enter для последней точки: 

set PG_PATH=C:\Program Files\PostgreSQL\14\bin
set DATA_DIR=C:\Program Files\PostgreSQL\14\data
set BACKUP_DIR=C:\Users\MagicBook\Desktop\practice_db\backup

REM 1. Остановка PostgreSQL
net stop postgresql-x64-14
timeout /t 5

REM 2. Очистка data директории
echo Очистка data директории...
rmdir /s /q "%DATA_DIR%"
mkdir "%DATA_DIR%"

REM 3. Восстановление из полного бэкапа
echo Восстановление из полного бэкапа...
"%PG_PATH%\pg_restore.exe" -C -d postgres -Fc "%BACKUP_FILE%"

if not "%RESTORE_TIME%"=="" (
    echo Настройка восстановления на время: %RESTORE_TIME%
    
    REM Создание recovery.conf
    echo restore_command = 'copy "C:\\Users\\MagicBook\\Desktop\\practice_db\\backup\\incremental\\%%f" "%%p"' > "%DATA_DIR%\recovery.signal"
    echo recovery_target_time = '%RESTORE_TIME%' >> "%DATA_DIR%\postgresql.conf"
    echo recovery_target_action = promote >> "%DATA_DIR%\postgresql.conf"
)

REM 4. Запуск PostgreSQL
net start postgresql-x64-14

echo ========================================
echo Восстановление завершено!
echo Проверьте логи в C:\Program Files\PostgreSQL\14\data\log
echo ========================================