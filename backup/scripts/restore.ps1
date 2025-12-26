# restore.ps1 - восстановление

param(
    [string]$BackupFile
)

Write-Host "=== ВОССТАНОВЛЕНИЕ ==="

if (-not $BackupFile) {
    Write-Host "Укажите файл бэкапа:"
    Write-Host "  .\restore.ps1 -BackupFile 'C:\путь\к\файлу.sql'"
    
    # Показываем доступные бэкапы
    $backupDir = "C:\Users\MagicBook\Desktop\practice_db\backup\full"
    if (Test-Path $backupDir) {
        Write-Host "`nДоступные бэкапы:"
        Get-ChildItem $backupDir -Filter *.sql | Select-Object -First 5 | ForEach-Object {
            Write-Host "  - $($_.Name)"
        }
    }
    exit
}

if (-not (Test-Path $BackupFile)) {
    Write-Host "Файл не найден: $BackupFile"
    exit
}

Write-Host "Восстановление из: $(Split-Path $BackupFile -Leaf)"
Write-Host "Это займет несколько секунд..."

# Восстанавливаем
& "C:\Program Files\PostgreSQL\14\bin\psql.exe" -h localhost -p 5432 -U postgres -d practice_db -f $BackupFile

if ($LASTEXITCODE -eq 0) {
    Write-Host "=== ВОССТАНОВЛЕНИЕ УСПЕШНО ==="
} else {
    Write-Host "=== ОШИБКА ВОССТАНОВЛЕНИЯ ==="
}