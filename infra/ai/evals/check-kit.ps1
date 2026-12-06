# Evals determinísticos do kit de IA. Ver README.md desta pasta.
$root = Resolve-Path (Join-Path $PSScriptRoot "..\..\..")
$errors = @()

# 1. frontmatter das skills
Get-ChildItem "$root\infra\ai\skills" -Directory | ForEach-Object {
    $f = Join-Path $_.FullName "SKILL.md"
    if (-not (Test-Path $f)) { $errors += "Skill sem SKILL.md: $($_.Name)"; return }
    $c = Get-Content $f -Raw
    if ($c -notmatch "(?m)^name:\s*$($_.Name)\s*$") { $errors += "name inválido em $($_.Name)" }
    if ($c -notmatch "(?m)^description:\s*\S") { $errors += "description ausente em $($_.Name)" }
}

# 2. caminhos citados existem
$docs = Get-ChildItem "$root\infra\ai", "$root\AGENTS.md", "$root\docs" -Recurse -Include *.md -File |
    Where-Object { $_.FullName -notmatch '\\infra\\ai\\tasks\\' }   # tasks citam arquivos ainda a criar
foreach ($d in $docs) {
    $text = Get-Content $d.FullName -Raw
    [regex]::Matches($text, '`((?:infra/ai|docs)/[^`\s*]+?)`') | ForEach-Object {
        $p = $_.Groups[1].Value
        if ($p -match '[<>]|\.\.|Txx|AAAA') { return }
        if (-not (Test-Path (Join-Path $root $p))) { $errors += "$($d.Name): caminho inexistente $p" }
    }
}

# 3. IDs das tasks existem na spec
$spec = Get-Content "$root\docs\spec.md" -Raw
Get-ChildItem "$root\infra\ai\tasks" -Filter "T*.md" | ForEach-Object {
    $t = Get-Content $_.FullName -Raw
    [regex]::Matches($t, '\b(REQ|AC|NFR)-\d{2}\b') | ForEach-Object { $_.Value } | Sort-Object -Unique | ForEach-Object {
        if ($spec -notmatch [regex]::Escape($_)) { $errors += "$($_) citado em task mas ausente na spec" }
    }
    foreach ($h in "RDD", "DoD|Definition of Done") {
        if ($t -notmatch "(?m)^##\s+($h)") { $errors += "$($_): seção $h ausente" }
    }
}

if ($errors) { $errors | ForEach-Object { Write-Error $_ }; exit 1 }
Write-Output "Kit OK"
