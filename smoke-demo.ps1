$ErrorActionPreference = 'Stop'
$base = 'http://localhost:8080'
$suffix = Get-Random -Maximum 99999

function Call($method, $url, $body) {
    try {
        if ($body) {
            $r = Invoke-WebRequest -UseBasicParsing -Uri $url -Method $method -ContentType 'application/json' -Body $body
        } else {
            $r = Invoke-WebRequest -UseBasicParsing -Uri $url -Method $method
        }
    } catch {
        $r = $_.Exception.Response
        $reader = New-Object System.IO.StreamReader($r.GetResponseStream())
        $content = $reader.ReadToEnd()
        Write-Host "$method $url -> $([int]$r.StatusCode)"
        Write-Host $content
        return $null
    }
    Write-Host "$method $url -> $($r.StatusCode)"
    if ($r.Headers.Location) { Write-Host "Location: $($r.Headers.Location)" }
    if ($r.Content) { Write-Host $r.Content }
    return $r
}

Write-Host "`n== 1. Departamento"
$r = Call Post "$base/api/v1/departments" "{`"name`":`"RH-$suffix`",`"costCenterCode`":`"CC-100`"}"
$deptName = "RH-$suffix"
$deptId = ([string]$r.Headers.Location -split '/')[-1]

Write-Host "`n== 2. Departamento duplicado (409)"
Call Post "$base/api/v1/departments" "{`"name`":`"$deptName`",`"costCenterCode`":`"CC-100`"}" | Out-Null

Write-Host "`n== 3. Cargo"
$r = Call Post "$base/api/v1/positions" '{"title":"Analista de RH","level":"pleno"}'
$posId = ([string]$r.Headers.Location -split '/')[-1]

Write-Host "`n== 4. Colaborador"
$email = "Ana.$suffix@Example.com"
$r = Call Post "$base/api/v1/employees" "{`"name`":`"Ana Souza`",`"email`":`"$email`",`"departmentId`":`"$deptId`",`"positionId`":`"$posId`"}"
$empId = ([string]$r.Headers.Location -split '/')[-1]

Write-Host "`n== 5. E-mail duplicado em outra caixa (409)"
Call Post "$base/api/v1/employees" "{`"name`":`"Ana`",`"email`":`"$($email.ToLower())`",`"departmentId`":`"$deptId`",`"positionId`":`"$posId`"}" | Out-Null

Write-Host "`n== 6. Listagem paginada"
Call Get "$base/api/v1/employees?page=0&size=5" | Out-Null

Write-Host "`n== 7. Busca por departamento"
Call Get "$base/api/v1/employees/search?department=$deptName" | Out-Null

Write-Host "`n== 8. Busca sem department (400)"
Call Get "$base/api/v1/employees/search" | Out-Null

Write-Host "`n== 9. Inativar (204) e repetir (204 sem novo evento)"
Call Delete "$base/api/v1/employees/$empId" | Out-Null
Call Delete "$base/api/v1/employees/$empId" | Out-Null

Write-Host "`n== 10. Id inexistente (404)"
Call Delete "$base/api/v1/employees/00000000-0000-0000-0000-000000000000" | Out-Null

Write-Host "`nemployeeId=$empId"
