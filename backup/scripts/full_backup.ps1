# full_backup.ps1 - полный бэкап

$backupDir = "C:\Users\MagicBook\Desktop\practice_db\backup\full"
$date = Get-Date -Format "yyyy-MM-dd_HH-mm"
$backupFile = "$backupDir\backup_$date.sql"

Write-Host "=== ПОЛНЫЙ БЭКАП ==="
Write-Host "Время: $(Get-Date -Format 'HH:mm:ss')"

# Создаем папку если нет
if (-not (Test-Path $backupDir)) {
    New-Item -ItemType Directory -Path $backupDir -Force
}

# Выполняем бэкап
Write-Host "Создание бэкапа..."
& "C:\Program Files\PostgreSQL\14\bin\pg_dump.exe" -h localhost -p 5432 -U postgres -d practice_db -f $backupFile

if ($LASTEXITCODE -eq 0) {
    $size = [math]::Round((Get-Item $backupFile).Length / 1KB, 2)
    Write-Host "УСПЕХ!"
    Write-Host "Файл: backup_$date.sql"
    Write-Host "Размер: $size KB"
    Write-Host "Путь: $backupFile"
} else {
    Write-Host "ОШИБКА!"
}

# Удаляем старые бэкапы (старше 3 дней)
$limit = (Get-Date).AddDays(-3)
$oldFiles = Get-ChildItem $backupDir -Filter *.sql | Where-Object { $_.LastWriteTime -lt $limit }

if ($oldFiles) {
    $oldFiles | Remove-Item -Force
    Write-Host "Удалено старых бэкапов: $($oldFiles.Count)"
}

Write-Host "=== ГОТОВО ==="