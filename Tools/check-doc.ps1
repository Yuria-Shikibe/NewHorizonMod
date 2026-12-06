# check-doc.ps1 - Single-file doc<->source confirmation (per-file status codes).
#
# Use before reading/editing a specific doc or source file to confirm its state.
# Accepts a Docs/API/*.md or a .java path (a .java is reverse-resolved to its API doc).
#
# Exit codes:
#   0 = OK         doc <-> primary .java correspond (source_hash matches; format fields legal)
#   1 = MISMATCH   source_hash mismatch -> doc is stale / describes a different state
#   2 = MISSING    a key file is absent (the doc, the .java it claims, or the doc for a .java)
#   3 = FORMAT     front matter missing/unparsable or required field illegal (api w/o source_hash)
#   4 = UNANCHORED no single .java anchor to hash-verify (directory/glob, or non-api doc/skip)
#   5 = USAGE      bad arguments or internal error
#
# Usage:
#   powershell -ExecutionPolicy Bypass -File Tools/check-doc.ps1 Docs/API/NHContent.md
#   powershell -ExecutionPolicy Bypass -File Tools/check-doc.ps1 src/newhorizon/content/NHContent.java
#   powershell -ExecutionPolicy Bypass -File Tools/check-doc.ps1 Docs/API/NHContent.md -Diag
param(
    [Parameter(Mandatory = $true, Position = 0)]
    [string]$Path,
    [switch]$Diag,
    [switch]$Fix
)

$ErrorActionPreference = "Stop"
Import-Module (Join-Path $PSScriptRoot "doc-common.psm1") -Force
$root = Get-DocRoot

function Exit-With([int]$Code, [string]$State, [string]$Message) {
    $color = switch ($Code) { 0 { "Green" } 1 { "Yellow" } 2 { "Red" } 3 { "Red" } 4 { "DarkGray" } default { "Cyan" } }
    Write-Host ("[{1}] {0}" -f $Message, $State) -ForegroundColor $color
    if ($Diag) { Write-Host "exit=$Code" -ForegroundColor DarkGray }
    exit $Code
}

$full = if ([System.IO.Path]::IsPathRooted($Path)) { $Path } else { Join-Path $root $Path }
if (-not (Test-Path -LiteralPath $full)) {
    Exit-With 2 "MISSING" "file not found: $Path"
}

$ext = [System.IO.Path]::GetExtension($full).ToLowerInvariant()

if ($ext -eq ".java") {
    $name = [System.IO.Path]::GetFileNameWithoutExtension($full)
    $candidate = Join-Path $root "Docs\API\$name.md"
    if (-not (Test-Path -LiteralPath $candidate)) {
        $apiDir = Join-Path $root "Docs\API"
        if (Test-Path -LiteralPath $apiDir) {
            foreach ($doc in Get-ChildItem -LiteralPath $apiDir -Filter "*.md" -File) {
                try {
                    $fm = Get-FrontMatter -Lines @([System.IO.File]::ReadAllText($doc.FullName,
                        (New-Object System.Text.UTF8Encoding($false))) -split "`n")
                    $sot = Get-PrimarySourceOfTruth $fm.Data
                }
                catch { continue }
                if ([string]::IsNullOrWhiteSpace($sot)) { continue }
                $sotFull = Join-Path $root ($sot.Replace("/", "\"))
                if ($sotFull -ieq $full) { $candidate = $doc.FullName; break }
            }
        }
    }
    if (-not (Test-Path -LiteralPath $candidate)) {
        Exit-With 2 "MISSING" "source '$name' has no Docs/API/$name.md"
    }
    Write-Host ("[info] source -> " + (Get-RelativePathCore $root $candidate)) -ForegroundColor Gray
    $full = $candidate
}

if ($ext -ne ".md" -and $ext -ne ".java") {
    Exit-With 5 "USAGE" "unsupported file type: $ext"
}

$rel = (Get-RelativePathCore $root $full).Replace("\", "/")

$text = [System.IO.File]::ReadAllText($full, (New-Object System.Text.UTF8Encoding($false)))
$lines = @($text -split "`n")

try { $fm = Get-FrontMatter -Lines $lines } catch {
    Exit-With 3 "FORMAT" "$rel :: front matter missing/unparsable"
}
$d = $fm.Data

$type = ""
if ($d.ContainsKey("type")) { $type = [string]$d["type"] }

foreach ($req in @("source_of_truth", "supersedes", "superseded_by")) {
    if (-not $d.ContainsKey($req)) { Exit-With 3 "FORMAT" "$rel :: required field '$req' missing" }
}
if (-not $d.ContainsKey("updated")) { Exit-With 3 "FORMAT" "$rel :: missing 'updated'" }
elseif ([string]$d["updated"] -notmatch '^\d{4}-\d{2}-\d{2}$') { Exit-With 3 "FORMAT" "$rel :: updated is not YYYY-MM-DD" }

$sot = Get-PrimarySourceOfTruth $d
if ([string]::IsNullOrWhiteSpace($sot)) {
    Exit-With 4 "UNANCHORED" "$rel :: no .java primary source_of_truth (cannot hash-verify)"
}

$hasHash = $d.ContainsKey("source_hash")

if ($type -eq "api" -and -not $hasHash) {
    if ($Fix -and -not $sot.Contains("*") -and $sot -match '\.java$') {
        $fixSrc = Join-Path $root $sot
        if (Test-Path -LiteralPath $fixSrc) {
            $h = Get-NormalizedSourceHash $fixSrc
            [void](Set-DocFieldValue -Path $full -Field "source_hash" -Value $h)
            Exit-With 0 "FIXED" "$rel :: source_hash written ($($h.Substring(0,12))) -> $sot"
        }
    }
    Exit-With 3 "FORMAT" "$rel :: type=api requires source_hash"
}

if ($sot.Contains("*")) {
    Exit-With 4 "UNANCHORED" "$rel :: primary source is a glob/entry pattern ('$sot'), no single anchor"
}

if ($sot.StartsWith("external/", [System.StringComparison]::Ordinal)) {
    Exit-With 4 "UNANCHORED" "$rel :: external source '$sot' (regenerate via Tools/reference-docgen.ps1)"
}

$src = Join-Path $root $sot
if (-not (Test-Path -LiteralPath $src)) {
    Exit-With 2 "MISSING" "$rel :: primary source_of_truth missing: $sot"
}
if ((Get-Item -LiteralPath $src).PSIsContainer) {
    Exit-With 4 "UNANCHORED" "$rel :: primary source_of_truth is a directory ('$sot'), no single anchor"
}
if ($sot -notmatch '\.java$') {
    Exit-With 4 "UNANCHORED" "$rel :: primary source is not a .java file ('$sot')"
}

if (-not $hasHash) {
    Exit-With 4 "UNANCHORED" "$rel :: non-api doc without source_hash (skip, no gate)"
}

$recorded = [string]$d["source_hash"]
if (-not (Test-Hex64 $recorded)) {
    Exit-With 3 "FORMAT" "$rel :: source_hash is not 64 hex"
}

$current = Get-NormalizedSourceHash $src
if ($current -eq $recorded) {
    Exit-With 0 "OK" "$rel :: matches $($recorded.Substring(0,12)) -> $sot"
}
if ($Fix) {
    [void](Set-DocFieldValue -Path $full -Field "source_hash" -Value $current)
    Exit-With 0 "FIXED" "$rel :: recomputed $($current.Substring(0,12)) -> $sot"
}
Exit-With 1 "MISMATCH" "$rel :: recorded $($recorded.Substring(0,12)) != current $($current.Substring(0,12)) -> $sot"
