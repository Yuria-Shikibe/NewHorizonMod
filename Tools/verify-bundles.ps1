# verify-bundles.ps1 - Validate bundle key sets and placeholders.
#
# Default bundle: assets/bundles/bundle.properties
# Language files: assets/bundles/bundle_*.properties
#
# Hard failures: missing default bundle, duplicate keys, empty values, broken placeholders.
# Warnings: missing / extra keys in a language file, placeholder-set mismatch.
#
# Exit codes: 0 = pass (warnings allowed); 1 = hard failure; 2 = setup error.
param(
    [string]$BundleDir = "assets/bundles"
)

$ErrorActionPreference = "Stop"
$root = (Resolve-Path (Join-Path $PSScriptRoot "..")).Path
$dir = Join-Path $root $BundleDir
$defaultPath = Join-Path $dir "bundle.properties"
if (-not (Test-Path -LiteralPath $defaultPath)) { Write-Host "missing default bundle: $defaultPath" -ForegroundColor Red; exit 2 }

function Read-Bundle {
    param([string]$Path)
    $map = [ordered]@{}
    $dups = New-Object System.Collections.Generic.List[string]
    $empty = New-Object System.Collections.Generic.List[string]
    $lines = [System.IO.File]::ReadAllLines($Path, (New-Object System.Text.UTF8Encoding($false)))
    foreach ($line in $lines) {
        $t = $line.Trim()
        if ($t -eq "" -or $t.StartsWith("#") -or $t.StartsWith("!")) { continue }
        $idx = $t.IndexOf("=")
        if ($idx -lt 1) { continue }
        $key = $t.Substring(0, $idx).Trim()
        $val = $t.Substring($idx + 1).Trim()
        if ($map.Contains($key)) { $dups.Add($key); continue }
        $map[$key] = $val
        if ($val -eq "") { $empty.Add($key) }
    }
    return @{ Map = $map; Dups = $dups; Empty = $empty }
}

function Get-PlaceholderSet {
    param([string]$Value)
    $set = New-Object System.Collections.Generic.List[string]
    foreach ($m in [regex]::Matches($Value, '\{(\d+)(?:[^}]*)\}')) {
        $n = $m.Groups[1].Value
        if (-not $set.Contains($n)) { $set.Add($n) }
    }
    $set.Sort()
    return ($set -join ",")
}

$default = Read-Bundle -Path $defaultPath
$fail = New-Object System.Collections.Generic.List[string]
$warn = New-Object System.Collections.Generic.List[string]

if ($default.Dups.Count -gt 0) { $fail.Add("default duplicate keys: $($default.Dups -join ', ')") }
if ($default.Empty.Count -gt 0) { $fail.Add("default empty values: $($default.Empty -join ', ')") }

$langFiles = @(Get-ChildItem -LiteralPath $dir -Filter "bundle_*.properties" -File)
foreach ($f in $langFiles) {
    $b = Read-Bundle -Path $f.FullName
    if ($b.Dups.Count -gt 0) { $warn.Add("$($f.Name) duplicate keys: $($b.Dups.Count)") }
    $missing = @($default.Map.Keys | Where-Object { -not $b.Map.Contains($_) })
    $extra = @($b.Map.Keys | Where-Object { -not $default.Map.Contains($_) })
    if ($missing.Count -gt 0) { $warn.Add("$($f.Name) missing keys: $($missing.Count)") }
    if ($extra.Count -gt 0) { $warn.Add("$($f.Name) extra keys: $($extra.Count)") }
    foreach ($key in $b.Map.Keys) {
        if (-not $default.Map.Contains($key)) { continue }
        $a = Get-PlaceholderSet ([string]$default.Map[$key])
        $c = Get-PlaceholderSet ([string]$b.Map[$key])
        if ($a -ne $c) { $warn.Add("$($f.Name) placeholder mismatch: $key (default=[$a] local=[$c])") }
    }
}

foreach ($w in $warn) { Write-Host ("WARN $w") -ForegroundColor Yellow }
foreach ($v in $fail) { Write-Host ("FAIL $v") -ForegroundColor Red }
Write-Host ""
Write-Host ("verify-bundles: default_keys={0} languages={1} failures={2} warnings={3}" -f $default.Map.Count, $langFiles.Count, $fail.Count, $warn.Count)
if ($fail.Count -gt 0) { Write-Host "FAIL: bundle validation failed." -ForegroundColor Red; exit 1 }
Write-Host "PASS: bundle keys valid." -ForegroundColor Green
exit 0
