<#
.SYNOPSIS
  Guardrail de migrations Flyway: bloqueia alteração/remoção de migration existente (imutabilidade por checksum).

.DESCRIPTION
  Compara HEAD com a base (merge-base) em src/main/resources/db/migration e falha se:
    - algum arquivo existente foi modificado, apagado ou renomeado (so e permitido status A = adicionado);
    - um arquivo novo nao segue V<versao>__descricao_snake.sql;
    - a versao nova nao e MAIOR que a maior versao ja existente na base (Flyway rejeita fora de ordem).
  Correção de schema = nova migration (skill flyway-migration).
  Funciona em Windows PowerShell 5.1 e pwsh (Linux/macOS). Exige historico git (fetch-depth: 0 no CI).

.PARAMETER Base
  Ref da base do PR (ex.: origin/main).
.PARAMETER Repo
  Raiz do repositorio git (padrao: raiz deste projeto).

.NOTES
  Codigos de saida: 0 = ok; 1 = violacao; 2 = erro de ambiente (ex.: ref base inexistente).
#>
param(
    [string]$Base = "origin/main",
    [string]$Repo = (Split-Path -Parent (Split-Path -Parent (Split-Path -Parent $PSCommandPath)))
)

$dir = "src/main/resources/db/migration"

& git -C $Repo rev-parse --verify --quiet "$Base^{commit}" *> $null
if ($LASTEXITCODE -ne 0) {
    Write-Error "Ref base '$Base' nao encontrada. No CI use actions/checkout com fetch-depth: 0."
    exit 2
}

$diff = & git -C $Repo diff --name-status --no-renames "$Base...HEAD" -- $dir
if ($LASTEXITCODE -ne 0) {
    Write-Error "Falha ao comparar HEAD com '$Base' (historico raso? use fetch-depth: 0)."
    exit 2
}

# Maior versao ja existente na base.
$baseFiles = & git -C $Repo ls-tree --name-only -r $Base -- $dir
$maxVersion = 0
foreach ($f in $baseFiles) {
    if ($f -match '(?:^|/)V(\d+)__') { $maxVersion = [Math]::Max($maxVersion, [int]$Matches[1]) }
}

$errors = @()
foreach ($line in @($diff)) {
    if ([string]::IsNullOrWhiteSpace($line)) { continue }
    $parts = $line -split "`t", 2
    $status = $parts[0]
    $path = $parts[1]
    $leaf = Split-Path -Leaf $path

    if ($status -ne "A") {
        $errors += "Migration existente nao pode ser alterada ou apagada (status $status): $path. Crie uma nova versao."
        continue
    }
    if ($leaf -notmatch '^V(\d+)__[a-z0-9_]+\.sql$') {
        $errors += "Nome invalido para nova migration: $leaf (esperado V<n>__descricao_snake.sql)."
        continue
    }
    $version = [int]$Matches[1]
    if ($version -le $maxVersion) {
        $errors += "Versao de $leaf deve ser maior que a ultima existente (V$maxVersion)."
    }
}

if ($errors.Count -gt 0) {
    $errors | ForEach-Object { Write-Error $_ }
    exit 1
}
Write-Output "Migrations OK (base $Base, ultima versao V$maxVersion)"
