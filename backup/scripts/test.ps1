# test.ps1 - тестирование

Write-Host "=== ТЕСТИРОВАНИЕ БЭКАПА ==="
Write-Host "1. Создаем полный бэкап..."
.\full_backup.ps1

Write-Host "`n2. Создаем инкрементный бэкап..."
.\wal_trigger.ps1

Write-Host "`n3. Проверяем созданные файлы:"

$fullDir = "C:\Users\MagicBook\Desktop\practice_db\backup\full"
$incDir = "C:\Users\MagicBook\Desktop\practice_db\backup\incremental"

Write-Host "`nПолные бэкапы ($fullDir):"
if (Test-Path $fullDir) {
    Get-ChildItem $fullDir -Filter *.sql | ForEach-Object {
        Write-Host "  - $($_.Name) ($([math]::Round($_.Length/1KB,2)) KB)"
    }
} else {
    Write-Host "  Папка не существует"
}

Write-Host "`nИнкрементные бэкапы ($incDir):"
if (Test-Path $incDir) {
    Get-ChildItem $incDir -Filter *.txt | ForEach-Object {
        Write-Host "  - $($_.Name)"
    }
} else {
    Write-Host "  Папка не существует"
}

Write-Host "`n=== ТЕСТ ЗАВЕРШЕН ==="
Write-Host "Если файлы создались - система работает!"