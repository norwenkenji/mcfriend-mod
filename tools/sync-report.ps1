#Requires -Version 5.1
<#
.SYNOPSIS
    Отчёт расхождения общего кода: common/ (1.21.1) против versions/forge-1.20.1/common/.

.DESCRIPTION
    В репозитории две копии общего кода, потому что API 1.20.1 и 1.21.1 расходятся.
    Правка в одной копии не появляется во второй сама — этот скрипт показывает, что разошлось.

    Ничего не меняет: только читает и печатает. Разошлось намеренно — значит, так и надо;
    разошлось случайно — значит, забыл перенести правку.

.PARAMETER Paths
    Что сравнивать (по умолчанию весь java-код обеих копий).

.EXAMPLE
    .\tools\sync-report.ps1
    .\tools\sync-report.ps1 -Summary
#>
[CmdletBinding()]
param(
    [switch] $Summary
)

$ErrorActionPreference = 'Stop'

$repo = Split-Path -Parent $PSScriptRoot
$leftRoot = Join-Path $repo 'common/src/main/java'
$rightRoot = Join-Path $repo 'versions/forge-1.20.1/common/src/main/java'

foreach ($p in @($leftRoot, $rightRoot)) {
    if (-not (Test-Path $p)) { throw "нет папки: $p" }
}

function Relative-Files([string] $root) {
    Get-ChildItem $root -Recurse -File -Filter '*.java' | ForEach-Object {
        [pscustomobject]@{
            Rel  = $_.FullName.Substring($root.Length).TrimStart('\', '/')
            Full = $_.FullName
            Hash = (Get-FileHash $_.FullName -Algorithm SHA256).Hash
            Size = $_.Length
        }
    }
}

$left = Relative-Files $leftRoot
$right = Relative-Files $rightRoot

$leftMap = @{}
foreach ($f in $left) { $leftMap[$f.Rel] = $f }
$rightMap = @{}
foreach ($f in $right) { $rightMap[$f.Rel] = $f }

$onlyLeft = @($left | Where-Object { -not $rightMap.ContainsKey($_.Rel) } | ForEach-Object { $_.Rel })
$onlyRight = @($right | Where-Object { -not $leftMap.ContainsKey($_.Rel) } | ForEach-Object { $_.Rel })
$changed = @($left | Where-Object { $rightMap.ContainsKey($_.Rel) -and $rightMap[$_.Rel].Hash -ne $_.Hash } | ForEach-Object { $_.Rel })

Write-Output '### Общий код: 1.21.1 (common/) против 1.20.1 (versions/forge-1.20.1/common/)'
Write-Output ("  файлов в 1.21.1: " + $left.Count + "   в 1.20.1: " + $right.Count)
Write-Output ("  только в 1.21.1:  " + $onlyLeft.Count)
Write-Output ("  только в 1.20.1:  " + $onlyRight.Count)
Write-Output ("  различаются:      " + $changed.Count)
Write-Output ''

$divergent = $onlyLeft.Count + $onlyRight.Count + $changed.Count
if ($divergent -eq 0) {
    Write-Output '  Копии совпадают полностью — переносить нечего.'
    exit 0
}

if (-not $Summary) {
    if ($onlyLeft.Count -gt 0) {
        Write-Output '### Есть в 1.21.1, нет в 1.20.1 — перенести, если это не новая фича:'
        $onlyLeft | Sort-Object | ForEach-Object { Write-Output ('  + ' + $_) }
        Write-Output ''
    }
    if ($onlyRight.Count -gt 0) {
        Write-Output '### Есть в 1.20.1, нет в 1.21.1 — так бывает: код есть только в старой версии'
        $onlyRight | Sort-Object | ForEach-Object { Write-Output ('  - ' + $_) }
        Write-Output ''
    }
    if ($changed.Count -gt 0) {
        Write-Output '### Различаются по содержимому — проверить, намеренно ли:'
        $changed | Sort-Object | ForEach-Object {
            $delta = $rightMap[$_].Size - $leftMap[$_].Size
            $sign = if ($delta -ge 0) { '+' } else { '' }
            Write-Output ('  ~ ' + $_ + '   (' + $sign + $delta + ' байт в 1.20.1)')
        }
        Write-Output ''
    }
}

Write-Output '### Что дальше'
@(
    'Разошлось намеренно (реалии API 1.20.1) — записать в versions/forge-1.20.1/DELTA.md:',
    '   файл, причина, чем проверено.',
    'Разошлось случайно — перенести правку во вторую копию и собрать обе цели:',
    '   .\tools\build-all.ps1 -Targets fabric-1.21.1,forge-1.20.1',
    '',
    'Проверить, что порт жив после правок в общем коде:',
    '   .\tools\build-all.ps1        (все четыре цели: 2 x 1.21.1-лоадеры, neoforge, 1.20.1)'
) | ForEach-Object { Write-Output ('  ' + $_) }
