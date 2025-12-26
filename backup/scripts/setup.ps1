# setup.ps1 - настройка резервного копирования

Write-Host "=== НАСТРОЙКА РЕЗЕРВНОГО КОПИРОВАНИЯ ==="

# 1. Создаем папки
$backupDir = "C:\Users\MagicBook\Desktop\practice_db\backup"

Write-Host "Создаем папки в: $backupDir"

@("full", "incremental", "scripts") | ForEach-Object {
    $path = "$backupDir\$_"
    if (-not (Test-Path $path)) {
        New-Item -ItemType Directory -Path $path -Force
        Write-Host "  Создана папка: $path"
    } else {
        Write-Host "  Папка уже существует: $path"
    }
}

Write-Host "Папки созданы успешно!"

# 2. Проверяем PostgreSQL
Write-Host "`nПроверяем PostgreSQL..."

try {
    & "C:\Program Files\PostgreSQL\14\bin\psql.exe" -h localhost -p 5432 -U postgres -c "SELECT version();" 2>$null
    Write-Host "PostgreSQL доступен"
} catch {
    Write-Host "PostgreSQL не отвечает. Проверьте пароль."
    Write-Host "Используйте пароль по умолчанию: 12345678"
}

# 3. Инструкция по настройке
Write-Host "`n=== ИНСТРУКЦИЯ ДЛЯ РУЧНОЙ НАСТРОЙКИ ==="
Write-Host "1. Откройте файл: C:\Program Files\PostgreSQL\14\data\postgresql.conf"
Write-Host "2. Добавьте в конец файла эти строки:"
Write-Host ""
Write-Host "# Резервное копирование"
Write-Host "wal_level = replica"
Write-Host "archive_mode = on"
Write-Host "archive_command = 'copy ""%p"" ""C:\Users\MagicBook\Desktop\practice_db\backup\incremental\%f""'"
Write-Host "max_wal_size = 1GB"
Write-Host ""
Write-Host "3. Перезапустите PostgreSQL:"
Write-Host "   - Откройте 'Службы' (services.msc)"
Write-Host "   - Найдите 'postgresql-x64-14'"
Write-Host "   - Нажмите 'Перезапустить'"
Write-Host "`n=== НАСТРОЙКА ЗАВЕРШЕНА ==="
Write-Host "Теперь создайте скрипты для бэкапов:"
Write-Host "1. full_backup.ps1 - полный бэкап"
Write-Host "2. wal_trigger.ps1 - инкрементный бэкап"
Write-Host "3. restore.ps1 - восстановление"
Write-Host "4. test.ps1 - тестирование"