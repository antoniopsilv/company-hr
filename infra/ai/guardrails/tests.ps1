<#
.SYNOPSIS
  Autoteste dos guardrails: cada guardrail precisa FALHAR quando deve e PASSAR quando esta correto.

.DESCRIPTION
  Roda os scripts reais contra copias/repositorios temporarios (nada do projeto e alterado):
    - check-migrations.ps1 em um repositorio git descartavel;
    - evals/check-kit.ps1 em uma copia do kit, quebrando um item por vez;
    - check-ai-usage.ps1 com um AI_USAGE.md SINTETICO (o diario real nao e lido, ver SECURITY.md).
  Saida 0 = todos os guardrails se comportam como esperado.
#>
$ErrorActionPreference = "Stop"
$root = (Resolve-Path (Join-Path $PSScriptRoot "../../..")).Path
$psExe = (Get-Process -Id $PID).Path
$work = Join-Path ([IO.Path]::GetTempPath()) ("guardrails-" + [guid]::NewGuid().ToString("N"))
New-Item -ItemType Directory -Path $work | Out-Null

$script:failures = @()
$script:passed = 0

function Invoke-Script([string]$Path, [string[]]$ScriptArgs = @()) {
    $ErrorActionPreference = "Continue"   # stderr do script filho e esperado (mensagens de erro), nao uma falha do harness
    $out = & $psExe -NoProfile -ExecutionPolicy Bypass -File $Path @ScriptArgs 2>&1 | Out-String
    [pscustomobject]@{ Code = $LASTEXITCODE; Output = $out }
}

function Check([string]$Name, $Result, [int]$ExpectedCode, [string]$ExpectedText = "") {
    $flat = $Result.Output -replace '\s+', ' '   # a saida do PowerShell quebra linhas em largura fixa
    $ok = ($Result.Code -eq $ExpectedCode) -and ($ExpectedText -eq "" -or $flat -match [regex]::Escape($ExpectedText))
    if ($ok) {
        $script:passed++
        Write-Output "  ok   $Name"
    } else {
        $script:failures += $Name
        Write-Output "  FAIL $Name (codigo $($Result.Code), esperado $ExpectedCode; texto esperado '$ExpectedText')"
        Write-Output ($Result.Output.Trim() -split "`n" | Select-Object -First 4 | ForEach-Object { "       | $_" })
    }
}

function Invoke-Git([string]$Dir, [string[]]$GitArgs) {
    & git -C $Dir -c user.name=guardrails -c user.email=guardrails@example.com -c core.autocrlf=false -c commit.gpgsign=false @GitArgs *> $null
    if ($LASTEXITCODE -ne 0) { throw "git $($GitArgs -join ' ') falhou em $Dir" }
}

function Write-Text([string]$Path, [string]$Text) {
    New-Item -ItemType Directory -Force -Path (Split-Path -Parent $Path) | Out-Null
    [IO.File]::WriteAllText($Path, $Text, (New-Object Text.UTF8Encoding($false)))
}

try {
    # ---------------------------------------------------------------- migrations
    Write-Output "check-migrations.ps1"
    $repo = Join-Path $work "repo"
    $mig = "src/main/resources/db/migration"
    New-Item -ItemType Directory -Path $repo | Out-Null
    Invoke-Git $repo @("init", "-q", "-b", "main")
    Write-Text "$repo/$mig/V1__create_base_schema.sql" "CREATE TABLE a (id int);`n"
    Invoke-Git $repo @("add", "-A"); Invoke-Git $repo @("commit", "-q", "-m", "base")
    $checker = Join-Path $root "infra/ai/guardrails/check-migrations.ps1"

    function New-Branch { Invoke-Git $repo @("checkout", "-q", "main"); Invoke-Git $repo @("branch", "-q", "-D", "feature") 2>$null; Invoke-Git $repo @("checkout", "-q", "-b", "feature") }
    function Commit-All { Invoke-Git $repo @("add", "-A"); Invoke-Git $repo @("commit", "-q", "-m", "change") }
    function Run-Mig { Invoke-Script $checker @("-Base", "main", "-Repo", $repo) }

    Invoke-Git $repo @("checkout", "-q", "-b", "feature")
    Check "sem mudancas nas migrations passa" (Run-Mig) 0 "Migrations OK"

    New-Branch; Write-Text "$repo/$mig/V2__add_column.sql" "ALTER TABLE a ADD COLUMN b int;`n"; Commit-All
    Check "nova migration V2 (A) passa" (Run-Mig) 0 "ultima versao V1"

    New-Branch; Write-Text "$repo/$mig/V1__create_base_schema.sql" "CREATE TABLE a (id bigint);`n"; Commit-All
    Check "editar migration existente (M) falha" (Run-Mig) 1 "nao pode ser alterada"

    New-Branch; Remove-Item "$repo/$mig/V1__create_base_schema.sql"; Commit-All
    Check "apagar migration existente (D) falha" (Run-Mig) 1 "nao pode ser alterada"

    New-Branch; Write-Text "$repo/$mig/V3_nome_errado.sql" "SELECT 1;`n"; Commit-All
    Check "nome fora do padrao V<n>__descricao falha" (Run-Mig) 1 "Nome invalido"

    New-Branch; Write-Text "$repo/$mig/V0__fora_de_ordem.sql" "SELECT 1;`n"; Commit-All
    Check "versao nova menor ou igual a ultima falha" (Run-Mig) 1 "maior que a ultima"

    New-Branch; Write-Text "$repo/README.md" "outro arquivo`n"; Commit-All
    Check "mudanca fora de db/migration passa" (Run-Mig) 0

    Check "ref base inexistente e erro de ambiente (codigo 2)" (Invoke-Script $checker @("-Base", "origin/nao-existe", "-Repo", $repo)) 2 "nao encontrada"

    # ---------------------------------------------------------------- check-kit (copia do kit)
    Write-Output "check-kit.ps1"
    function New-KitCopy([string]$Name) {
        $dst = Join-Path $work $Name
        New-Item -ItemType Directory -Path $dst | Out-Null
        Copy-Item -Recurse -Path (Join-Path $root "infra") -Destination (Join-Path $dst "infra")
        Copy-Item -Recurse -Path (Join-Path $root "docs") -Destination (Join-Path $dst "docs")
        Copy-Item -Path (Join-Path $root "AGENTS.md") -Destination $dst
        $dst
    }
    function Run-Kit([string]$Dir) { Invoke-Script (Join-Path $Dir "infra/ai/evals/check-kit.ps1") }
    $skill = "infra/ai/skills/test-strategy/SKILL.md"

    $k = New-KitCopy "kit-ok"
    Check "kit intacto passa" (Run-Kit $k) 0 "Kit OK"

    $k = New-KitCopy "kit-skill"
    $text = [IO.File]::ReadAllText((Join-Path $k $skill)) -replace "(?m)^name:.*\r?\n", ""
    Write-Text (Join-Path $k $skill) $text
    Check "skill sem 'name' falha" (Run-Kit $k) 1

    $k = New-KitCopy "kit-link"
    Write-Text (Join-Path $k "docs/quebrado.md") "Veja ``docs/nao-existe.md`` para detalhes.`n"
    Check "link para arquivo inexistente falha" (Run-Kit $k) 1

    $k = New-KitCopy "kit-id"
    Write-Text (Join-Path $k "infra/ai/tasks/T99-teste.md") "# T99`nSpec: REQ-99`n## RDD`nx`n## DoD`ny`n"
    Check "REQ citado na task e ausente da spec falha" (Run-Kit $k) 1

    $k = New-KitCopy "kit-dod"
    Write-Text (Join-Path $k "infra/ai/tasks/T99-teste.md") "# T99`nSpec: REQ-01`n## RDD`nx`n"
    Check "task sem DoD falha" (Run-Kit $k) 1

    $session = "docs/ai-sessions/2026-12-06-T99.md"
    $k = New-KitCopy "kit-session-ok"
    Write-Text (Join-Path $k $session) "# Sessao T99`n## Ciclo`nx`n## Verificacao`n- verify EXIT 0, contato ana@example.com`n"
    Check "evidencia valida (com Verificacao, e-mail sintetico) passa" (Run-Kit $k) 0

    $k = New-KitCopy "kit-session-noverify"
    Write-Text (Join-Path $k $session) "# Sessao T99`n## Ciclo`nx`n"
    Check "evidencia sem secao Verificacao falha" (Run-Kit $k) 1 "Verifica"

    $k = New-KitCopy "kit-session-email"
    Write-Text (Join-Path $k $session) "# Sessao T99`n## Verificacao`nContato real: joao.silva@gmail.com`n"
    Check "evidencia com e-mail real (nao sintetico) falha" (Run-Kit $k) 1 "e-mail"

    $k = New-KitCopy "kit-session-secret"
    Write-Text (Join-Path $k $session) "# Sessao T99`n## Verificacao`npassword=Sup3rS3cr3t!`n"
    Check "evidencia com credencial falha" (Run-Kit $k) 1 "credencial"

    # ---------------------------------------------------------------- diario (sintetico)
    Write-Output "check-ai-usage.ps1"
    function New-UsageTree([string]$Name, [int[]]$Sections) {
        $dst = Join-Path $work $Name
        New-Item -ItemType Directory -Path (Join-Path $dst "infra/ai") -Force | Out-Null
        Copy-Item (Join-Path $root "infra/ai/check-ai-usage.ps1") (Join-Path $dst "infra/ai/")
        $body = ($Sections | ForEach-Object { "## $_. Secao $_`ntexto`n" }) -join "`n"
        Write-Text (Join-Path $dst "AI_USAGE.md") "# Diario sintetico`n$body"
        Join-Path $dst "infra/ai/check-ai-usage.ps1"
    }
    Check "diario com 10 secoes passa" (Invoke-Script (New-UsageTree "usage-ok" (1..10))) 0 "10 se"
    Check "diario sem a secao 7 falha" (Invoke-Script (New-UsageTree "usage-miss" @(1, 2, 3, 4, 5, 6, 8, 9, 10))) 1 "7"
}
finally {
    Remove-Item -Recurse -Force $work -ErrorAction SilentlyContinue
}

Write-Output ""
if ($script:failures.Count -gt 0) {
    Write-Output "Guardrails com falha no autoteste ($($script:failures.Count)): $($script:failures -join '; ')"
    exit 1
}
Write-Output "Guardrails OK ($($script:passed) verificacoes)"
exit 0   # $LASTEXITCODE herdado dos scripts filhos (esperado 1 nos casos negativos) nao pode vazar como codigo de saida

