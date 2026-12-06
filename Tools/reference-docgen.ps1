# reference-docgen.ps1 - Generate per-type reference docs for an external Java source tree.
#
# Default target: the local Mindustry repository at E:\project\MindustryModDevLib\Mindustry,
# tag v160.1 (the version pinned by NewHorizon's build.gradle). The working tree is NOT
# touched: sources are exported with `git archive` into a temporary directory.
#
# Output (per public type):
#   Docs/reference/mindustry/<package path>/<Type>.md
# plus:
#   Docs/reference/mindustry/README.md
#   Docs/reference/mindustry/_manifest.json
#
# Reference docs carry:
#   type: reference, owner: reference
#   source_repo / source_rev / source_commit
#   source_hash (SHA256 of the exported source file)
#   source_of_truth: [external/mindustry/core/src/mindustry/...]
#
# They are excluded from active doc freshness gates; use this script to regenerate.
#
# Usage:
#   powershell -ExecutionPolicy Bypass -File Tools/reference-docgen.ps1
#   powershell -ExecutionPolicy Bypass -File Tools/reference-docgen.ps1 -Rev v160.1 -Force
#   powershell -ExecutionPolicy Bypass -File Tools/reference-docgen.ps1 -RepoPath <path> -Rev <tag> -SourceSubdir core/src/mindustry
#
# Exit codes: 0 = ok; 1 = error; 2 = usage.
param(
    [string]$RepoPath = "E:\project\MindustryModDevLib\Mindustry",
    [string]$Rev = "v160.1",
    [string]$SourceSubdir = "core/src/mindustry",
    [string]$OutDir = "Docs/reference/mindustry",
    [string]$SourceRepo = "https://github.com/Anuken/Mindustry",
    [string]$PackagePrefix = "mindustry",
    [string]$ExternalRoot = "external/mindustry",
    [string]$Title = "Mindustry",
    [switch]$Force
)

$ErrorActionPreference = "Stop"
Import-Module (Join-Path $PSScriptRoot "doc-common.psm1") -Force

$root = Get-DocRoot
$outRoot = Join-Path $root $OutDir

if (-not (Test-Path -LiteralPath $RepoPath)) { throw "repo not found: $RepoPath" }
$commit = (& git -C $RepoPath rev-parse --verify "$Rev^{commit}" 2>$null | Select-Object -First 1)
if (-not $commit) { throw "cannot resolve revision '$Rev' in $RepoPath" }

Write-Host "reference-docgen: repo=$RepoPath rev=$Rev commit=$commit" -ForegroundColor Cyan

$tempBase = Join-Path (Join-Path $env:TEMP "opencode") ("reference-" + ($Rev -replace '[^\w\.\-]', '_'))
if (Test-Path -LiteralPath $tempBase) { Remove-Item -LiteralPath $tempBase -Recurse -Force }
New-Item -ItemType Directory -Path $tempBase -Force | Out-Null
$zip = Join-Path $tempBase "src.zip"
& git -C $RepoPath archive --format=zip -o $zip $Rev $SourceSubdir
if ($LASTEXITCODE -ne 0) { throw "git archive failed for $Rev $SourceSubdir" }
$extract = Join-Path $tempBase "src"
Expand-Archive -LiteralPath $zip -DestinationPath $extract -Force
$sourceRoot = Join-Path $extract ($SourceSubdir -replace '/', '\')
if (-not (Test-Path -LiteralPath $sourceRoot)) { throw "extracted source root not found: $sourceRoot" }

function Get-JavaTypes {
    param([string]$File)
    $text = [System.IO.File]::ReadAllText($File, (New-Object System.Text.UTF8Encoding($false)))
    $pkg = ""
    if ($text -match '(?m)^\s*package\s+([\w\.]+)\s*;') { $pkg = $Matches[1] }
    $types = New-Object System.Collections.Generic.List[object]
    $kindRegex = '(?m)^public\s+(?:(?:final|abstract|sealed|non-sealed|static)\s+)*(class|interface|enum|record)\s+(\w+)'
    foreach ($m in [regex]::Matches($text, $kindRegex)) {
        $types.Add([pscustomobject]@{
            Name = $m.Groups[2].Value
            Kind = $m.Groups[1].Value
            Package = $pkg
            File = $File
            Text = $text
            DeclIndex = $m.Index
        })
    }
    return $types
}

function Get-JavaDocSummary {
    param([string]$Text, [int]$DeclIndex)
    if ($DeclIndex -le 0) { return "" }
    $prefix = $Text.Substring(0, $DeclIndex)
    $idx = $prefix.LastIndexOf("/**")
    if ($idx -lt 0) { return "" }
    $end = $prefix.IndexOf("*/", $idx)
    if ($end -lt 0) { return "" }
    $tail = $prefix.Substring($end + 2).Trim()
    if ($tail -ne "" -and $tail -notmatch '^(@[\w\.]+(\([^)]*\))?\s*)+$') { return "" }
    $doc = $prefix.Substring($idx, $end - $idx + 2)
    $body = $doc.Substring(3, $doc.Length - 5)
    $buf = New-Object System.Collections.Generic.List[string]
    foreach ($line in ($body -split "`n")) {
        $s = $line -replace '^\s*\*\s?', ''
        $s = $s.Trim()
        if ($s -match '^@') { break }
        if ($s -ne "") { $buf.Add($s) }
    }
    $out = ($buf -join " ")
    $out = $out -replace '<[^>]+>', ''
    $out = $out -replace '\s+', ' '
    if ($out.Length -gt 1600) { $out = $out.Substring(0, 1600) + "..." }
    return $out.Trim()
}

function Get-JavaImports {
    param([string]$Text)
    $result = New-Object System.Collections.Generic.List[string]
    foreach ($m in [regex]::Matches($Text, '(?m)^\s*import\s+(?:static\s+)?([\w\.]+)\s*;')) {
        $imp = $m.Groups[1].Value
        if ($imp -match '^(mindustry|arc)\.') {
            if (-not $result.Contains($imp)) { $result.Add($imp) }
        }
    }
    return $result
}

function Get-SignatureLines {
    param([object]$Type)
    $lines = @($Type.Text -split "`n")
    $result = New-Object System.Collections.Generic.List[string]
    $inType = $false
    $depth = 0
    foreach ($line in $lines) {
        if (-not $inType) {
            if ($line -match ('^\s*public\s+(?:(?:final|abstract|sealed|non-sealed|static)\s+)*(?:class|interface|enum|record)\s+' + [regex]::Escape($Type.Name) + '\b')) {
                $inType = $true
                $result.Add($line.Trim())
                $depth += ([regex]::Matches($line, '\{')).Count - ([regex]::Matches($line, '\}')).Count
            }
            continue
        }
        if ($depth -le 0 -and $result.Count -gt 1) { break }
        $trim = $line.Trim()
        if ($trim -match '^(public|protected)\s' -and ($trim -match '\(' -or $trim -match ';\s*$')) {
            $result.Add($trim)
            if ($result.Count -ge 100) { break }
        }
        $depth += ([regex]::Matches($line, '\{')).Count - ([regex]::Matches($line, '\}')).Count
        if ($depth -le 0) { break }
    }
    return $result
}

function Get-DocRelativePath {
    param([object]$Type)
    $pkg = $Type.Package
    if ($pkg -eq $PackagePrefix) { $pkg = "" }
    elseif ($pkg.StartsWith($PackagePrefix + ".", [System.StringComparison]::Ordinal)) {
        $pkg = $pkg.Substring($PackagePrefix.Length + 1)
    }
    $dir = $pkg -replace '\.', '\'
    if ($dir -ne "") { return Join-Path $dir "$($Type.Name).md" }
    return "$($Type.Name).md"
}

$types = New-Object System.Collections.Generic.List[object]
foreach ($f in Get-ChildItem -LiteralPath $sourceRoot -Recurse -File -Filter "*.java") {
    foreach ($t in Get-JavaTypes -File $f.FullName) {
        $t | Add-Member -NotePropertyName Rel -NotePropertyValue ((Get-RelativePathCore $sourceRoot $f.FullName).Replace("\", "/"))
        $types.Add($t)
    }
}
Write-Host "public types=$($types.Count) source files=$(@(Get-ChildItem -LiteralPath $sourceRoot -Recurse -File -Filter '*.java').Count)" -ForegroundColor Cyan

if (-not (Test-Path -LiteralPath $outRoot)) { New-Item -ItemType Directory -Path $outRoot -Force | Out-Null }
$today = (Get-Date).ToString("yyyy-MM-dd")
$manifestTypes = New-Object System.Collections.Generic.List[object]
$written = 0
$skipped = 0
$packageCounts = @{}

foreach ($t in $types) {
    $relDoc = Get-DocRelativePath -Type $t
    $docPath = Join-Path $outRoot $relDoc
    $docDir = Split-Path -Parent $docPath
    if (-not (Test-Path -LiteralPath $docDir)) { New-Item -ItemType Directory -Path $docDir -Force | Out-Null }

    $hash = Get-NormalizedSourceHash $t.File
    $externalSource = $ExternalRoot.TrimEnd('/') + "/" + ($SourceSubdir.TrimEnd('/') + "/" + $t.Rel)
    $summary = Get-JavaDocSummary -Text $t.Text -DeclIndex $t.DeclIndex
    $imports = Get-JavaImports -Text $t.Text
    $sig = Get-SignatureLines -Type $t
    $decl = (($t.Text.Substring($t.DeclIndex) -split "`n")[0]).Trim()

    if ((Test-Path -LiteralPath $docPath) -and -not $Force) {
        $skipped++
    }
    else {
        $sb = New-Object System.Text.StringBuilder
        [void]$sb.AppendLine("---")
        [void]$sb.AppendLine("title: $($t.Name)")
        [void]$sb.AppendLine("type: reference")
        [void]$sb.AppendLine("status: current")
        [void]$sb.AppendLine("authority: current-reference")
        [void]$sb.AppendLine("owner: reference")
        [void]$sb.AppendLine("updated: $today")
        [void]$sb.AppendLine("source_repo: $SourceRepo")
        [void]$sb.AppendLine("source_rev: $Rev")
        [void]$sb.AppendLine("source_commit: $commit")
        [void]$sb.AppendLine("source_hash: $hash")
        [void]$sb.AppendLine("source_of_truth:")
        [void]$sb.AppendLine("  - $externalSource")
        [void]$sb.AppendLine("supersedes: null")
        [void]$sb.AppendLine("superseded_by: null")
        [void]$sb.AppendLine("---")
        [void]$sb.AppendLine("")
        [void]$sb.AppendLine("# $($t.Name)")
        [void]$sb.AppendLine("")
        [void]$sb.AppendLine("> Reference snapshot from ``$SourceRepo`` at ``$Rev`` (``$commit``).")
        [void]$sb.AppendLine("> Auto-extracted from $Title source; this is NOT a New Horizon implementation contract.")
        [void]$sb.AppendLine("")
        [void]$sb.AppendLine("<!-- docgen:reference -->")
        [void]$sb.AppendLine("")
        [void]$sb.AppendLine("## Package")
        [void]$sb.AppendLine("``$($t.Package)``")
        [void]$sb.AppendLine("")
        [void]$sb.AppendLine("## Declaration")
        [void]$sb.AppendLine("``$decl``")
        [void]$sb.AppendLine("")
        [void]$sb.AppendLine("## Javadoc")
        if ($summary -ne "") { [void]$sb.AppendLine($summary) }
        else { [void]$sb.AppendLine("No type-level Javadoc was extracted; see the declaration and members.") }
        [void]$sb.AppendLine("")
        [void]$sb.AppendLine("## Public members")
        if ($sig.Count -gt 1) {
            [void]$sb.AppendLine("````java")
            foreach ($s in $sig) { [void]$sb.AppendLine($s) }
            [void]$sb.AppendLine("````")
        }
        else {
            [void]$sb.AppendLine("No public/protected members were extracted; see the source.")
        }
        [void]$sb.AppendLine("")
        [void]$sb.AppendLine("## Imports")
        if ($imports.Count -gt 0) {
            foreach ($imp in ($imports | Select-Object -First 40)) { [void]$sb.AppendLine("- ``$imp``") }
        }
        else {
            [void]$sb.AppendLine("- No `mindustry.*` / `arc.*` imports were extracted.")
        }
        [void]$sb.AppendLine("")
        [void]$sb.AppendLine("## Source")
        [void]$sb.AppendLine("- ``$($SourceSubdir.TrimEnd('/'))/$($t.Rel)``")
        [void]$sb.AppendLine("- SHA256: ``$hash``")
        [void]$sb.AppendLine("")
        [System.IO.File]::WriteAllText($docPath, $sb.ToString(), (New-Object System.Text.UTF8Encoding($false)))
        $written++
    }

    $manifestTypes.Add([pscustomobject]@{
        type = $t.Name
        kind = $t.Kind
        package = $t.Package
        source = $externalSource
        hash = $hash
        doc = $relDoc.Replace("\", "/")
    })
    $pkgKey = if ($t.Package -eq $PackagePrefix) { "(root)" } elseif ($t.Package.StartsWith($PackagePrefix + ".")) { ($t.Package.Substring($PackagePrefix.Length + 1) -split '\.')[0] } else { $t.Package }
    if ($packageCounts.ContainsKey($pkgKey)) { $packageCounts[$pkgKey]++ } else { $packageCounts[$pkgKey] = 1 }
}

$manifest = [ordered]@{
    generated_at = (Get-Date).ToString("yyyy-MM-ddTHH:mm:ssK")
    source_repo = $SourceRepo
    source_rev = $Rev
    source_commit = $commit
    source_subdir = $SourceSubdir
    doc_count = $manifestTypes.Count
    types = $manifestTypes
}
$manifestPath = Join-Path $outRoot "_manifest.json"
[System.IO.File]::WriteAllText($manifestPath, ($manifest | ConvertTo-Json -Depth 6), (New-Object System.Text.UTF8Encoding($false)))

$readme = New-Object System.Text.StringBuilder
[void]$readme.AppendLine("# $Title Reference Documentation")
[void]$readme.AppendLine("")
[void]$readme.AppendLine("Auto-generated per-type reference for $Title **$Rev** (``$commit``).")
[void]$readme.AppendLine("This directory is a local reference snapshot, not part of the New Horizon implementation contract.")
[void]$readme.AppendLine("")
[void]$readme.AppendLine("- Source: $SourceRepo")
[void]$readme.AppendLine("- Revision: ``$Rev`` / ``$commit``")
[void]$readme.AppendLine("- Source subdir: ``$SourceSubdir``")
[void]$readme.AppendLine("- Generated: $((Get-Date).ToString('yyyy-MM-dd HH:mm:ss'))")
[void]$readme.AppendLine("- Public types: $($manifestTypes.Count)")
[void]$readme.AppendLine("- Per-type SHA256 + git revision: see ``_manifest.json`` and each document's front matter.")
[void]$readme.AppendLine("")
[void]$readme.AppendLine("## Regenerate")
[void]$readme.AppendLine("")
[void]$readme.AppendLine('```powershell')
[void]$readme.AppendLine("powershell -ExecutionPolicy Bypass -File Tools/reference-docgen.ps1 -RepoPath `"$RepoPath`" -Rev `"$Rev`" -SourceSubdir `"$SourceSubdir`" -OutDir `"$OutDir`" -SourceRepo `"$SourceRepo`" -PackagePrefix `"$PackagePrefix`" -ExternalRoot `"$ExternalRoot`" -Title `"$Title`" -Force")
[void]$readme.AppendLine('```')
[void]$readme.AppendLine("")
[void]$readme.AppendLine("## Packages")
[void]$readme.AppendLine("")
[void]$readme.AppendLine("| Package | Types |")
[void]$readme.AppendLine("|---|---:|")
foreach ($k in ($packageCounts.Keys | Sort-Object)) {
    [void]$readme.AppendLine("| ``$k`` | $($packageCounts[$k]) |")
}
[void]$readme.AppendLine("")
[System.IO.File]::WriteAllText((Join-Path $outRoot "README.md"), $readme.ToString(), (New-Object System.Text.UTF8Encoding($false)))

Write-Host "reference-docgen: written=$written skipped=$skipped manifest=$($manifestTypes.Count)" -ForegroundColor Cyan
Write-Host "output: $OutDir" -ForegroundColor Cyan
exit 0
