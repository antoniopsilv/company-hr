# Verifica que AI_USAGE.md mantém as 10 seções exigidas. Portável (Windows PowerShell 5.1 e pwsh).
$file = Join-Path $PSScriptRoot "../../AI_USAGE.md"
$content = Get-Content $file -Raw
$missing = 1..10 | Where-Object { $content -notmatch "(?m)^## $_\. " }
if ($missing) { Write-Error "Seções ausentes em AI_USAGE.md: $($missing -join ', ')"; exit 1 }
Write-Output "AI_USAGE.md OK (10 seções)"