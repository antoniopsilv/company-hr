# Evals determinísticos do kit de IA. Ver README.md desta pasta.
# Portável: Windows PowerShell 5.1 e pwsh (Linux/macOS).
$root = (Resolve-Path (Join-Path $PSScriptRoot "../../..")).Path
$errors = @()

# 1. frontmatter das skills
Get-ChildItem (Join-Path $root "infra/ai/skills") -Directory | ForEach-Object {
    $f = Join-Path $_.FullName "SKILL.md"
    if (-not (Test-Path $f)) { $errors += "Skill sem SKILL.md: $($_.Name)"; return }
    $c = Get-Content $f -Raw
    if ($c -notmatch "(?m)^name:\s*$($_.Name)\s*$") { $errors += "name inválido em $($_.Name)" }
    if ($c -notmatch "(?m)^description:\s*\S") { $errors += "description ausente em $($_.Name)" }
}

# 2. caminhos citados existem
$docs = Get-ChildItem (Join-Path $root "infra/ai"), (Join-Path $root "AGENTS.md"), (Join-Path $root "docs") -Recurse -Include *.md -File |
    Where-Object { $_.FullName -notmatch '[\\/]infra[\\/]ai[\\/]tasks[\\/]' }   # tasks citam arquivos ainda a criar
foreach ($d in $docs) {
    $text = Get-Content $d.FullName -Raw
    [regex]::Matches($text, '`((?:infra/ai|docs)/[^`\s*]+?)`') | ForEach-Object {
        $p = $_.Groups[1].Value
        if ($p -match '[<>]|\.\.|Txx|AAAA') { return }
        if (-not (Test-Path (Join-Path $root $p))) { $errors += "$($d.Name): caminho inexistente $p" }
    }
}

# 3. IDs das tasks existem na spec
$spec = Get-Content (Join-Path $root "docs/spec.md") -Raw
Get-ChildItem (Join-Path $root "infra/ai/tasks") -Filter "T*.md" | ForEach-Object {
    $task = $_.Name
    $t = Get-Content $_.FullName -Raw
    [regex]::Matches($t, '\b(REQ|AC|NFR)-\d{2}\b') | ForEach-Object { $_.Value } | Sort-Object -Unique | ForEach-Object {
        if ($spec -notmatch [regex]::Escape($_)) { $errors += "${task}: $($_) citado em task mas ausente na spec" }
    }
    foreach ($h in "RDD", "DoD|Definition of Done") {
        if ($t -notmatch "(?m)^##\s+($h)") { $errors += "${task}: seção $h ausente" }
    }
}

# 4. evidências das sessões (docs/ai-sessions/AAAA-MM-DD-Txx.md): estrutura e sanitização
$sessions = Join-Path $root "docs/ai-sessions"
if (Test-Path $sessions) {
    Get-ChildItem $sessions -Filter "*-T*.md" -File | ForEach-Object {
        $name = $_.Name
        $c = Get-Content $_.FullName -Raw
        if ($c -notmatch "(?m)^##\s+Verifica") { $errors += "${name}: seção 'Verificação' ausente na evidência" }
        # e-mails só sintéticos (example.com/company.com); qualquer outro pode ser dado pessoal
        [regex]::Matches($c, '[\w.+-]+@[\w-]+(?:\.[\w-]+)+') | ForEach-Object {
            if ($_.Value -notmatch '@(?:[\w-]+\.)*(example\.(com|org)|company\.com)$') {
                $errors += "${name}: e-mail não sintético na evidência ($($_.Value)); use @example.com"
            }
        }
        # credenciais literais
        if ($c -match '(?im)\b(senha|password|passwd|secret|token|api[_-]?key)\s*[=:]\s*[^\s`''"]{6,}') {
            $errors += "${name}: possível credencial literal na evidência (senha/token/secret)"
        }
    }
}

if ($errors) { $errors | ForEach-Object { Write-Error $_ }; exit 1 }
Write-Output "Kit OK"