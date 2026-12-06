# verify-doc-freshness.ps1 - Check API/module doc freshness against primary Java source.
#
# Per doc:
#   - NOHASH    : type=api doc without a source_hash field (format violation)
#   - BADHASH   : source_hash present but not 64 hex
#   - BREAKREF  : primary source_of_truth .java file missing from disk
#   - STALE     : current normalized SHA256 != recorded source_hash -> needs re-review
#   - OK        : hashes match
#
# Gate semantics:
#   - HARD: STALE/BREAKREF on a hard-gate source prefix, or any failure with -FailOnStale
#   - SOFT: otherwise reported as warnings, exit 0
#   - NOHASH: warning by default; with -RequireHash treated as failure
#
# -RefreshSoft: every SOFT-gate STALE / NOHASH doc gets its source_hash recomputed and
# written, meaning "we re-reviewed and the narrative needs no change". Hard-gate docs
# are intentionally left for human handling.
#
# Usage:
#   powershell -ExecutionPolicy Bypass -File Tools/verify-doc-freshness.ps1
#   powershell -ExecutionPolicy Bypass -File Tools/verify-doc-freshness.ps1 -Scope all
#   powershell -ExecutionPolicy Bypass -File Tools/verify-doc-freshness.ps1 -FailOnStale -RequireHash
#   powershell -ExecutionPolicy Bypass -File Tools/verify-doc-freshness.ps1 -RefreshSoft
param(
    [Parameter(Position = 0, ValueFromRemainingArguments = $true)]
    [string[]]$Path,
    [ValidateSet("api","all")]
    [string]$Scope = "api",
    [switch]$FailOnStale,
    [switch]$RequireHash,
    [switch]$RefreshSoft
)

$ErrorActionPreference = "Stop"
Import-Module (Join-Path $PSScriptRoot "doc-common.psm1") -Force

$root = Get-DocRoot
$policy = Import-DocPolicy (Join-Path $root "Tools\docgen\doc-policy.json")
$hardPrefixes = @($policy.hardGateSourcePrefixes)

$files = New-Object System.Collections.Generic.List[string]
if ($Path.Count -gt 0) {
    foreach ($p in $Path) {
        $full = if ([System.IO.Path]::IsPathRooted($p)) { $p } else { Join-Path $root $p }
        if (-not (Test-Path -LiteralPath $full)) { throw "doc file not found: $full" }
        $files.Add($full)
    }
}
else {
    if ($Scope -eq "api") {
        $apiDir = Join-Path $root "Docs\API"
        if (Test-Path -LiteralPath $apiDir) {
            Get-ChildItem -LiteralPath $apiDir -Filter "*.md" -File | ForEach-Object {
                if ($_.Name -ieq "README.md") { return }
                $files.Add($_.FullName)
            }
        }
    }
    else {
        foreach ($f in (Get-ActiveDocFiles -Root $root)) { $files.Add($f) }
    }
}

function Test-HardPath {
    param([string]$Path2)
    $norm = $Path2.Replace("\", "/")
    foreach ($pre in $hardPrefixes) {
        if ($norm.StartsWith($pre.Replace("\", "/"), [System.StringComparison]::OrdinalIgnoreCase)) { return $true }
    }
    return $false
}

function Scan-Docs {
    param([System.Collections.Generic.List[string]]$Docs)
    $results = New-Object System.Collections.Generic.List[object]
    foreach ($file in $Docs) {
        $text = [System.IO.File]::ReadAllText($file, (New-Object System.Text.UTF8Encoding($false)))
        $doc = [System.IO.Path]::GetFileName($file)
        $primary = $null
        $recordedHash = $null
        $docType = ""

        try {
            $fm = Get-FrontMatter -Lines @($text -split "`n")
            $data = $fm.Data
            if ($data.ContainsKey("source_hash")) { $recordedHash = [string]$data["source_hash"] }
            if ($data.ContainsKey("type")) { $docType = [string]$data["type"] }
            $primary = Get-PrimarySourceOfTruth $data
        }
        catch {
            $results.Add([pscustomobject]@{ Doc = $doc; Path = $file; Primary = $null; CurrentHash = $null; State = "NOFM"; Detail = "no/parse-error front matter"; Hard = $false })
            continue
        }

        $state = "OK"
        $detail = ""
        $hard = $false
        $current = $null

        if ([string]::IsNullOrWhiteSpace($recordedHash)) {
            if ($docType -eq "api") {
                $state = "NOHASH"
                $detail = "type=api doc missing source_hash"
            }
            else {
                $state = "SKIP"
                $detail = "non-api doc without source_hash (skip)"
            }
        }
        elseif (-not (Test-Hex64 $recordedHash)) {
            $state = "BADHASH"
            $detail = "source_hash is not 64 hex"
        }
        elseif ([string]::IsNullOrWhiteSpace($primary) -or $primary -notmatch '\.java$') {
            $state = "NOFREF"
            $detail = "no primary .java source_of_truth ('$primary')"
        }
        else {
            $src = Join-Path $root $primary
            if (-not (Test-Path -LiteralPath $src) -or (Get-Item -LiteralPath $src).PSIsContainer) {
                $state = "BREAKREF"
                $detail = "primary source missing/not a file: $primary"
                $hard = Test-HardPath $primary
            }
            else {
                $current = Get-NormalizedSourceHash $src
                if ($current -ne $recordedHash) {
                    $state = "STALE"
                    $detail = "recorded $($recordedHash.Substring(0,12)) != current $($current.Substring(0,12))"
                    $hard = Test-HardPath $primary
                }
                else {
                    $detail = "matches ($($recordedHash.Substring(0,12)))"
                }
            }
        }

        $results.Add([pscustomobject]@{ Doc = $doc; Path = $file; Primary = $primary; CurrentHash = $current; State = $state; Detail = $detail; Hard = $hard })
    }
    return $results
}

$results = Scan-Docs -Docs $files

if ($RefreshSoft) {
    Write-Host ""
    Write-Host "refresh-soft: re-verify & rewrite source_hash for SOFT-gate stale / no-hash docs" -ForegroundColor Cyan
    $refreshed = 0
    foreach ($r in $results) {
        if ($r.Hard) { continue }
        if ($r.State -ne "STALE" -and $r.State -ne "NOHASH") { continue }
        if ([string]::IsNullOrWhiteSpace($r.Primary) -or $r.Primary -notmatch '\.java$') { continue }
        $src = Join-Path $root $r.Primary
        if (-not (Test-Path -LiteralPath $src) -or (Get-Item -LiteralPath $src).PSIsContainer) { continue }
        $current = Get-NormalizedSourceHash $src
        if (Set-DocFieldValue -Path $r.Path -Field "source_hash" -Value $current) {
            Write-Host ("  refresh {0} -> {1} ({2})" -f $r.Doc, $current.Substring(0, 12), $r.Primary) -ForegroundColor Gray
            $refreshed++
        }
    }
    Write-Host "refresh-soft: $refreshed doc(s) recomputed." -ForegroundColor Cyan
    $results = Scan-Docs -Docs $files
}

$summary = @{}
foreach ($r in $results) {
    $summary[$r.State] = 1 + $summary[$r.State]
}

Write-Host ""
Write-Host "verify-doc-freshness - $($files.Count) doc(s) checked"
Write-Host ("  {0,-9} {1}" -f "STATE", "COUNT")

$states = "OK", "STALE", "NOHASH", "BADHASH", "BREAKREF", "NOFREF", "NOFM", "SKIP"
foreach ($s in $states) {
    if ($summary.ContainsKey($s) -and $summary[$s] -gt 0) {
        $color = switch ($s) {
            "OK"     { "Green" }
            "STALE"  { if ((($results | Where-Object { $_.State -eq $s }).Hard)) { "Red" } else { "Yellow" } }
            default  { "Yellow" }
        }
        Write-Host ("  {0,-9} {1}" -f $s, $summary[$s]) -ForegroundColor $color
    }
}

$stale = @($results | Where-Object { $_.State -eq "STALE" -or $_.State -eq "BREAKREF" })
$noHash = @($results | Where-Object { $_.State -eq "NOHASH" })
$hardFailed = @($stale | Where-Object { $_.Hard })
$softFailed = @($stale | Where-Object { -not $_.Hard })

if ($stale.Count -gt 0) {
    Write-Host ""
    Write-Host "Stale / broken docs:" -ForegroundColor Yellow
    foreach ($r in @($results | Where-Object { $_.State -eq "STALE" -or $_.State -eq "BREAKREF" })) {
        $prefix = if ($r.Hard) { "HARD" } else { "soft" }
        Write-Host ("  [{0,-5}] {1}: {2}" -f $prefix, $r.Doc, $r.Detail) -ForegroundColor $(if ($r.Hard) { "Red" } else { "Yellow" })
    }
}

$failed = $false
$failReasons = New-Object System.Collections.Generic.List[string]

if ($hardFailed.Count -gt 0) {
    $failed = $true
    [void]$failReasons.Add("$($hardFailed.Count) STALE/BREAKREF on hard-gate namespace")
}
if ($FailOnStale -and $softFailed.Count -gt 0) {
    $failed = $true
    [void]$failReasons.Add("-FailOnStale: $($softFailed.Count) soft stale doc(s)")
}
if ($RequireHash -and $noHash.Count -gt 0) {
    $failed = $true
    [void]$failReasons.Add("-RequireHash: $($noHash.Count) doc(s) missing source_hash")
}

Write-Host ""
if ($failed) {
    Write-Host "FAIL: $($failReasons -join '; ')" -ForegroundColor Red
    exit 1
}
if ($stale.Count -gt 0 -or $noHash.Count -gt 0 -or $summary["NOFM"] -gt 0 -or $summary["BADHASH"] -gt 0 -or $summary["NOFREF"] -gt 0) {
    Write-Host "PASS (soft warnings only; use -FailOnStale/-RequireHash to harden)" -ForegroundColor Yellow
    exit 0
}
Write-Host "PASS: all docs fresh." -ForegroundColor Green
exit 0
