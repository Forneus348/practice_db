# wal_trigger.ps1 - инкрементный бэкап

$incDir = "C:\Users\MagicBook\Desktop\practice_db\backup\incremental"
$logFile = "C:\Users\MagicBook\Desktop\practice_db\backup\backup.log"
$date = Get-Date -Format "yyyy-MM-dd HH:mm:ss"

Write-Host "=== ИНКРЕМЕНТНЫЙ БЭКАП ==="
Write-Host "Время: $date"

# Создаем папку если нет
if (-not (Test-Path $incDir)) {
    New-Item -ItemType Directory -Path $incDir -Force
}

# Создаем тестовый WAL файл
$walFile = "$incDir\wal_$(Get-Date -Format 'yyyyMMdd_HHmmss').txt"
"WAL архив создан: $date" | Out-File $walFile

Write-Host "Создан WAL файл: $(Split-Path $walFile -Leaf)"

# Записываем в лог
"[$date] Инкрементный бэкап выполнен" | Out-File $logFile -Append

Write-Host "=== ГОТОВО ==="