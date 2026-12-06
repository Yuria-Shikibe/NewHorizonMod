# update-source-hash.ps1 - Write/refresh the `source_hash` front matter field of doc files.
#
# source_hash = SHA256(normalized primary source_of_truth .java). The hash is only written
# by this script (single writer); docgen never writes hashes.
#
# Usage:
#   powershell -ExecutionPolicy Bypass -File Tools/update-source-hash.ps1 -Path Docs/API/NHContent.md
#   powershell -ExecutionPolicy Bypass -File Tools/update-source-hash.ps1 -All
#   powershell -ExecutionPolicy Bypass -File Tools/update-source-hash.ps1 -All -WhatIf
# Exit codes: 0 = ok (with per-file report); 1 = error; 2 = usage.
param(
    [Parameter(Position = 0, ValueFromRemainingArguments = $true)]
    [string[]]$Path,
    [switch]$All,
    [switch]$WhatIf
)

$ErrorActionPreference = "Stop"
Import-Module (Join-Path $PSScriptRoot "doc-common.psm1") -Force

$root = Get-DocRoot
$docsDir = Join-Path $root "Docs\API"

function Write-Report {
    param([string]$File, [string]$State, [string]$Detail)
    Write-Host ("{0,-4} {1}  {2}" -f $State, $File, $Detail)
}

if (-not $All -and $Path.Count -eq 0) {
    Write-Host "usage: update-source-hash.ps1 -Path <file.md> [...] | -All [-WhatIf]" -ForegroundColor Yellow
    exit 2
}

$files = New-Object System.Collections.Generic.List[string]
if ($All) {
    if (-not (Test-Path -LiteralPath $docsDir)) { throw "docs directory not found: $docsDir" }
    Get-ChildItem -LiteralPath $docsDir -Filter "*.md" -File | ForEach-Object { $files.Add($_.FullName) }
}
else {
    foreach ($p in $Path) {
        $full = if ([System.IO.Path]::IsPathRooted($p)) { $p } else { Join-Path $root $p }
        if (-not (Test-Path -LiteralPath $full)) { throw "doc file not found: $full" }
        $files.Add($full)
    }
}

$changed = 0
$skipped = 0
foreach ($file in $files) {
    $text = [System.IO.File]::ReadAllText($file, (New-Object System.Text.UTF8Encoding($false)))
    try {
        $fm = Get-FrontMatter -Lines @($text -split "`n")
    }
    catch {
        Write-Report $file "SKIP" ("no/yaml front matter: {0}" -f $_.Exception.Message)
        $skipped++
        continue
    }
    $primary = Get-PrimarySourceOfTruth $fm.Data
    if ([string]::IsNullOrWhiteSpace($primary) -or $primary -notmatch '\.java$') {
        Write-Report $file "SKIP" "no primary .java source_of_truth"
        $skipped++
        continue
    }
    $src = Join-Path $root $primary
    if (-not (Test-Path -LiteralPath $src)) {
        Write-Report $file "SKIP" "primary source missing: $primary"
        $skipped++
        continue
    }
    if ((Get-Item -LiteralPath $src).PSIsContainer) {
        Write-Report $file "SKIP" "primary source is a directory: $primary"
        $skipped++
        continue
    }

    $hash = Get-NormalizedSourceHash $src
    $newText = Merge-FrontMatterField -Text $text -Field "source_hash" -Value $hash

    if ($newText -eq $text) {
        Write-Report $file "OK  " "hash matches ($($hash.Substring(0, 12)))"
    }
    else {
        if ($WhatIf) {
            Write-Report $file "DRY " "would write $($hash.Substring(0,12))... -> $primary"
        }
        else {
            [System.IO.File]::WriteAllText($file, $newText, (New-Object System.Text.UTF8Encoding($false)))
            Write-Report $file "WRITE" "$($hash.Substring(0,12))... -> $primary"
        }
        $changed++
    }
}

Write-Host ""
Write-Host "updated=$changed skipped=$skipped total=$($files.Count)" -ForegroundColor Cyan
if ($skipped -gt 0) { Write-Host "WARN: $skipped doc(s) skipped (no front matter / no primary .java)." -ForegroundColor Yellow }
exit 0
