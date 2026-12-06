# verify-doc-format.ps1 - Lint doc front matter against the governance format rules.
#
# Default scope: all active markdown under Docs/ (excludes Docs/archived, Docs/history, README).
# Can also accept explicit paths.
#
# Enforced:
#   1. parseable front matter; type=api documents must carry source_hash (64 hex)
#   2. enum validity (type/status/authority/owner)
#   3. updated: YYYY-MM-DD
#   4. source_of_truth: non-empty; primary entry must resolve on disk
#   5. one-primary rule: type=api docs should declare exactly one main .java file
#
# Exit codes: 0 = pass; 1 = hard format violations; 2 = usage/error.
param(
    [Parameter(Position = 0, ValueFromRemainingArguments = $true)]
    [string[]]$Path,
    [switch]$IncludeReference
)

$ErrorActionPreference = "Stop"
Import-Module (Join-Path $PSScriptRoot "doc-common.psm1") -Force

$root = Get-DocRoot
$files = New-Object System.Collections.Generic.List[string]
if ($Path.Count -gt 0) {
    foreach ($p in $Path) {
        $full = if ([System.IO.Path]::IsPathRooted($p)) { $p } else { Join-Path $root $p }
        if (-not (Test-Path -LiteralPath $full)) { throw "doc file not found: $full" }
        $files.Add($full)
    }
}
else {
    foreach ($f in (Get-ActiveDocFiles -Root $root)) { $files.Add($f) }
    if ($IncludeReference) {
        $refRoot = Join-Path $root "Docs\reference"
        if (Test-Path -LiteralPath $refRoot) {
            Get-ChildItem -LiteralPath $refRoot -Recurse -Filter "*.md" -File | ForEach-Object {
                if ($_.Name -ieq "README.md") { return }
                $files.Add($_.FullName)
            }
        }
    }
}

$enumStatus = @("draft","proposed","approved","implementing","current","completed","superseded","archived","deprecated")
$enumAuthority = @("normative","current-reference","proposal","process","historical")
$enumType = @("architecture","design","plan","performance","project","history","standard","api","reference")
$enumOwner = @("content","block","unit","event","net","ui","graphics","asset","debug","project","reference")
$requiredFields = @("title","type","status","authority","owner","updated","source_of_truth","supersedes","superseded_by")

$violations = New-Object System.Collections.Generic.List[string]
$warnings = New-Object System.Collections.Generic.List[string]

foreach ($file in $files) {
    if ([System.IO.Path]::GetFileName($file) -ieq "README.md") { continue }
    $rel = (Get-RelativePathCore $root $file).Replace("\", "/")
    $text = [System.IO.File]::ReadAllText($file, (New-Object System.Text.UTF8Encoding($false)))
    try { $fm = Get-FrontMatter -Lines @($text -split "`n") }
    catch {
        $violations.Add("$rel :: missing/unparseable front matter")
        continue
    }
    $d = $fm.Data

    foreach ($rf in $requiredFields) {
        if (-not $d.ContainsKey($rf)) { $violations.Add("$rel :: missing required field '$rf'") }
    }

    $type = if ($d.ContainsKey("type")) { [string]$d["type"] } else { "" }
    if ($type -ne "" -and -not ($enumType -contains $type)) { $violations.Add("$rel :: invalid type '$type'") }
    if ($d.ContainsKey("status") -and -not ($enumStatus -contains [string]$d["status"])) { $violations.Add("$rel :: invalid status '$($d['status'])'") }
    if ($d.ContainsKey("authority") -and -not ($enumAuthority -contains [string]$d["authority"])) { $violations.Add("$rel :: invalid authority '$($d['authority'])'") }
    if ($d.ContainsKey("owner") -and -not ($enumOwner -contains [string]$d["owner"])) { $violations.Add("$rel :: invalid owner '$($d['owner'])'") }

    if ($d.ContainsKey("updated")) {
        $up = [string]$d["updated"]
        if ($up -notmatch '^\d{4}-\d{2}-\d{2}$') { $violations.Add("$rel :: updated is not YYYY-MM-DD ('$up')") }
    }

    $sot = Get-PrimarySourceOfTruth $d
    $sotGlob = (-not [string]::IsNullOrWhiteSpace($sot)) -and $sot.Contains("*")

    if ($type -eq "api" -or $type -eq "reference") {
        if (-not $d.ContainsKey("source_hash") -and $sotGlob) {
            $warnings.Add("$rel :: glob/entry primary has no source_hash (source_hash skipped)")
        }
        elseif (-not $d.ContainsKey("source_hash")) {
            $violations.Add("$rel :: type=$type requires source_hash")
        }
        elseif (-not (Test-Hex64 ([string]$d["source_hash"]))) {
            $violations.Add("$rel :: source_hash is not 64 hex")
        }
    }

    if ($type -eq "reference") {
        foreach ($rf in @("source_repo","source_rev","source_commit")) {
            if (-not $d.ContainsKey($rf)) { $violations.Add("$rel :: type=reference requires '$rf'") }
        }
    }

    if ([string]::IsNullOrWhiteSpace($sot)) {
        $violations.Add("$rel :: source_of_truth missing primary entry")
    }
    else {
        $src = Join-Path $root $sot
        if ($sotGlob) {
            $warnings.Add("$rel :: primary source is a glob/entry pattern ('$sot')")
        }
        elseif ($sot.StartsWith("external/", [System.StringComparison]::Ordinal)) {
            if ($type -ne "reference") { $warnings.Add("$rel :: external source path outside type=reference ('$sot')") }
        }
        elseif (-not (Test-Path -LiteralPath $src)) {
            $violations.Add("$rel :: primary source_of_truth not found: $sot")
        }
    }

    if ($type -eq "api" -and $d.ContainsKey("source_of_truth")) {
        $sotVal = $d["source_of_truth"]
        if ($sotVal -is [System.Collections.IList]) {
            $javaCount = @($sotVal | Where-Object { $_ -like "*.java" }).Count
            if ($javaCount -gt 1) {
                $warnings.Add("$rel :: $javaCount .java entries in source_of_truth (expect a single primary; others go to related)")
            }
        }
    }
}

foreach ($w in $warnings) { Write-Host ("WARN $w") -ForegroundColor Yellow }
foreach ($v in $violations) { Write-Host ("FAIL $v") -ForegroundColor Red }

Write-Host ""
Write-Host ("verify-doc-format: {0} doc(s), {1} violation(s), {2} warning(s)." -f $files.Count, $violations.Count, $warnings.Count)
if ($violations.Count -gt 0) { Write-Host "FAIL: format gate - fix violations before merging." -ForegroundColor Red; exit 1 }
Write-Host "PASS: front matter format valid." -ForegroundColor Green
exit 0
