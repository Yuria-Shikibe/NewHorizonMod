# verify-arch-rules.ps1 - Package-level dependency assertions for Java sources.
#
# Reads Tools/docgen/doc-policy.json archRules:
#   { "id", "from" (package prefix), "to" (package prefix), "forbidden", "enforce", "note" }
# Enforced violations exit 1; acknowledged pending rules (enforce=false) are warnings.
#
# Exit codes: 0 = no enforced violation; 1 = enforced violation; 2 = usage/error.
param(
    [string]$SourceRoot = "src"
)

$ErrorActionPreference = "Stop"
Import-Module (Join-Path $PSScriptRoot "doc-common.psm1") -Force

$root = Get-DocRoot
$policy = Import-DocPolicy (Join-Path $root "Tools\docgen\doc-policy.json")
$rules = @($policy.archRules)
$srcRoot = Join-Path $root $SourceRoot
if (-not (Test-Path -LiteralPath $srcRoot)) { throw "source root not found: $srcRoot" }

$violations = New-Object System.Collections.Generic.List[string]
$warnings = New-Object System.Collections.Generic.List[string]
$fileCount = 0

foreach ($file in Get-ChildItem -LiteralPath $srcRoot -Recurse -Filter "*.java" -File) {
    $fileCount++
    $rel = (Get-RelativePathCore $root $file.FullName).Replace("\", "/")
    $pkg = ""
    $imports = New-Object System.Collections.Generic.List[string]
    foreach ($line in [System.IO.File]::ReadLines($file.FullName)) {
        if ($line -match '^\s*package\s+([\w\.]+)\s*;') { $pkg = $Matches[1]; continue }
        if ($line -match '^\s*import\s+(?:static\s+)?([\w\.]+)\s*;') { $imports.Add($Matches[1]) }
    }
    if ([string]::IsNullOrWhiteSpace($pkg)) { continue }

    foreach ($rule in $rules) {
        if (-not $rule.forbidden) { continue }
        $from = [string]$rule.from
        $to = [string]$rule.to
        if (-not $pkg.StartsWith($from, [System.StringComparison]::Ordinal)) { continue }
        foreach ($imp in $imports) {
            if ($imp.StartsWith($to, [System.StringComparison]::Ordinal)) {
                $msg = "$rel :: package '$pkg' must not depend on '$to' (import $imp) [rule=$($rule.id)]"
                if ($rule.enforce -eq $false) {
                    $note = if ($rule.note) { " note=$($rule.note)" } else { "" }
                    $warnings.Add($msg + $note)
                }
                else {
                    $violations.Add($msg)
                }
            }
        }
    }
}

foreach ($w in $warnings) { Write-Host ("WARN $w") -ForegroundColor Yellow }
foreach ($v in $violations) { Write-Host ("FAIL $v") -ForegroundColor Red }

Write-Host ""
Write-Host ("verify-arch-rules: {0} file(s), {1} rule(s), {2} violation(s), {3} warning(s)." -f $fileCount, @($rules).Count, $violations.Count, $warnings.Count)
if ($violations.Count -gt 0) { Write-Host "FAIL: architecture dependency rule violated." -ForegroundColor Red; exit 1 }
Write-Host "PASS: architecture dependency rules valid." -ForegroundColor Green
exit 0
