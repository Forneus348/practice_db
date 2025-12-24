# incremental_backup.ps1 - исправленная версия
$BackupDir = "C:\Users\MagicBook\Desktop\practice_db\backup"
$IncrementalDir = "$BackupDir\incremental"
$LogFile = "$BackupDir\backup.log"
$Date = Get-Date -Format "yyyy-MM-dd HH:mm:ss"

# Функция для логирования
function Write-Log {
    param([string]$Message)
    $logMessage = "[$Date] $Message"
    Add-Content -Path $LogFile -Value $logMessage -Encoding UTF8
    Write-Host $logMessage
}

Write-Log "=== ЗАПУСК ИНКРЕМЕНТНОГО БЭКАПА ==="

# 1. Проверяем, запущен ли PostgreSQL
$pgService = Get-Service -Name "postgresql-x64-14" -ErrorAction SilentlyContinue
if (-not $pgService -or $pgService.Status -ne "Running") {
    Write-Log "ОШИБКА: PostgreSQL не найден или не запущен"
    exit 1
}

# 2. Принудительно переключаем WAL
Write-Log "Переключение WAL..."
$result = & "C:\Program Files\PostgreSQL\14\bin\psql.exe" -h localhost -p 5432 -U postgres -d practice_db -c "SELECT pg_switch_wal();" 2>&1
Write-Log "Результат: $result"

# 3. Проверяем, есть ли новые WAL файлы
$walDir = "C:\Program Files\PostgreSQL\14\data\pg_wal"
$archiveDir = $IncrementalDir

# Создаем папку, если не существует
if (-not (Test-Path $archiveDir)) {
    New-Item -ItemType Directory -Path $archiveDir -Force
    Write-Log "Создана папка: $archiveDir"
}

# 4. Ожидаем создания WAL файлов
Start-Sleep -Seconds 2

# 5. Копируем WAL файлы
Write-Log "Поиск WAL файлов..."
$walFiles = Get-ChildItem -Path $walDir -Filter "*.partial" -ErrorAction SilentlyContinue
if ($walFiles) {
    foreach ($file in $walFiles) {
        $destPath = Join-Path $archiveDir $file.Name
        Copy-Item -Path $file.FullName -Destination $destPath -Force
        Write-Log "Скопирован: $($file.Name)"
    }
} else {
    Write-Log "Нет .partial файлов"
    # Ищем обычные WAL файлы (16-ричные имена)
    $walFiles = Get-ChildItem -Path $walDir -File | Where-Object { $_.Name -match "^[0-9A-F]{24}$" }
    if ($walFiles) {
        $latestFile = $walFiles | Sort-Object LastWriteTime -Descending | Select-Object -First 1
        $destPath = Join-Path $archiveDir $latestFile.Name
        Copy-Item -Path $latestFile.FullName -Destination $destPath -Force
        Write-Log "Скопирован последний WAL: $($latestFile.Name)"
    }
}

# 6. Проверяем архив
$archivedFiles = Get-ChildItem -Path $archiveDir -ErrorAction SilentlyContinue
if ($archivedFiles) {
    Write-Log "Файлы в архиве:"
    foreach ($file in $archivedFiles | Sort-Object LastWriteTime -Descending | Select-Object -First 5) {
        Write-Log "  - $($file.Name) (размер: $([math]::Round($file.Length/1KB,2)) KB)"
    }
} else {
    Write-Log "Архив пуст!"
}

Write-Log "=== ИНКРЕМЕНТНЫЙ БЭКАП ЗАВЕРШЕН ==="