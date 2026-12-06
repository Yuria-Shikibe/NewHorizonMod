# docgen-run.ps1 - Lightweight Java docgen CLI for the New Horizon doc governance.
#
# Commands:
#   new <java path|Type> [-Owner <owner>] [--auto] [--force] [--dry]
#   new-all [--auto] [--dry] [--limit N] [--force]
#   pending
#   coverage [--list N] [--fail]
#   owners
#   signatures <java path|Type>
#
# `--auto` produces a source-derived reference doc (Javadoc summary + signatures +
# dependencies + rule reminders) instead of the TODO skeleton. Auto docs carry
# `<!-- docgen:auto -->`; skeletons carry `<!-- docgen:skeleton -->`.
#
# This tool only extracts top-level public types and simple public/protected members
# with regexes. It is intentionally NOT a full Java parser. For exact signatures,
# prefer reading the source.
#
# Exit codes: 0 = ok; 1 = error/not found; 2 = usage.
param(
    [Parameter(Position = 0, ValueFromRemainingArguments = $true)]
    [string[]]$DocgenArgs
)

$ErrorActionPreference = "Stop"
Import-Module (Join-Path $PSScriptRoot "doc-common.psm1") -Force

$root = Get-DocRoot
$policy = Import-DocPolicy (Join-Path $root "Tools\docgen\doc-policy.json")
$srcRoot = Join-Path $root "src"
$apiDir = Join-Path $root "Docs\API"

if ($DocgenArgs.Count -eq 0) {
    Write-Host "usage: docgen-run.ps1 new|new-all|pending|coverage|signatures ..." -ForegroundColor Yellow
    exit 2
}

function Get-GitSnapshot {
    $rev = ""
    $dirty = $false
    try {
        $rev = (& git -C $root rev-parse --short HEAD 2>$null | Select-Object -First 1)
        $status = @(& git -C $root status --porcelain 2>$null)
        $dirty = $status.Count -gt 0
    }
    catch { }
    return @{ Rev = $rev; Dirty = $dirty }
}

function Get-JavaInfo {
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
            Rel = ((Get-RelativePathCore $root $File).Replace("\", "/"))
            Text = $text
            DeclIndex = $m.Index
        })
    }
    return $types
}

function Get-AllTypes {
    $result = New-Object System.Collections.Generic.List[object]
    $scanRoot = Join-Path $srcRoot "newhorizon"
    if (-not (Test-Path -LiteralPath $scanRoot)) { throw "source root not found: $scanRoot" }
    foreach ($f in Get-ChildItem -LiteralPath $scanRoot -Recurse -Filter "*.java" -File) {
        foreach ($t in Get-JavaInfo -File $f.FullName) { $result.Add($t) }
    }
    return $result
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
    if ($out.Length -gt 1400) { $out = $out.Substring(0, 1400) + "..." }
    return $out.Trim()
}

function Get-JavaImports {
    param([string]$Text)
    $result = New-Object System.Collections.Generic.List[string]
    foreach ($m in [regex]::Matches($Text, '(?m)^\s*import\s+(?:static\s+)?([\w\.]+)\s*;')) {
        $imp = $m.Groups[1].Value
        if ($imp -match '^(newhorizon|mindustry|arc)\.') {
            if (-not $result.Contains($imp)) { $result.Add($imp) }
        }
    }
    return $result
}

function Get-JavaDeclarationLine {
    param([string]$Text, [int]$DeclIndex)
    if ($DeclIndex -lt 0) { return "" }
    $line = ($Text.Substring($DeclIndex) -split "`n")[0]
    return $line.Trim()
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
            if ($result.Count -ge 80) { break }
        }
        $depth += ([regex]::Matches($line, '\{')).Count - ([regex]::Matches($line, '\}')).Count
        if ($depth -le 0) { break }
    }
    return $result
}

function Get-PackageSuffix {
    param([object]$Type, [int]$Depth)
    $segments = @($Type.Package -split '\.' | Where-Object { $_ -ne "" })
    if ($segments.Count -eq 0) { return "" }
    $start = [Math]::Max(0, $segments.Count - $Depth)
    return ($segments[$start..($segments.Count - 1)] -join '-')
}

function Get-ApiDocFileName {
    param([object]$Type, [object[]]$AllTypes)
    $same = @($AllTypes | Where-Object { $_.Name -eq $Type.Name })
    if ($same.Count -le 1) { return "$($Type.Name).md" }
    for ($depth = 1; $depth -le 8; $depth++) {
        $suffix = Get-PackageSuffix -Type $Type -Depth $depth
        if ($suffix -eq "") { continue }
        $candidate = "$($Type.Name).$suffix.md"
        $collision = $false
        foreach ($other in $same) {
            if ($other.Rel -eq $Type.Rel) { continue }
            if ((Get-PackageSuffix -Type $other -Depth $depth) -eq $suffix) { $collision = $true; break }
        }
        if (-not $collision) { return $candidate }
    }
    $hash = [Math]::Abs($Type.Rel.GetHashCode())
    return "$($Type.Name).$hash.md"
}

function Get-ExistingApiSources {
    $set = @{}
    if (-not (Test-Path -LiteralPath $apiDir)) { return $set }
    foreach ($f in Get-ChildItem -LiteralPath $apiDir -Filter "*.md" -File) {
        if ($f.Name -ieq "README.md") { continue }
        try {
            $text = [System.IO.File]::ReadAllText($f.FullName, (New-Object System.Text.UTF8Encoding($false)))
            $fm = Get-FrontMatter -Lines @($text -split "`n")
            $sot = Get-PrimarySourceOfTruth $fm.Data
            if (-not [string]::IsNullOrWhiteSpace($sot)) {
                $set[$sot.Replace("\", "/").ToLowerInvariant()] = $f.FullName
            }
        }
        catch { }
    }
    return $set
}

function Get-AutoConstraint {
    param([string]$Owner)
    switch ($Owner) {
        "content" { return 'Load order is fixed by `NewHorizon.loadContent()`; do not rename published content IDs; headless paths must not touch client textures.' }
        "block"   { return '`update()` runs on both sides; `draw()` is client-only; keep save/config fields stable; avoid per-frame scans.' }
        "unit"    { return 'Registered entities participate in `EntityMapping`; validate client input on the server; avoid per-frame allocations.' }
        "event"   { return 'Server-authoritative state; sync via `NHCall` / `Packet`; do not block the main loop.' }
        "net"     { return '`handleServer` must validate player, team, permissions and target existence; never trust client values.' }
        "ui"      { return 'Client-only; initialize after `ClientLoadEvent`; use `Core.bundle` for user-visible text.' }
        "graphics"{ return 'Client-only; skip on `Vars.headless`; cache textures and release GL resources.' }
        "asset"   { return 'Use `new-horizon-*` names; add bundle keys for user-visible text; do not hardcode UI strings.' }
        "debug"   { return 'Gate behind `DEBUGGING`; no debug output in hot paths; do not mutate save/network state.' }
        default   { return 'Follow `AGENTS.md` client/server/headless separation, stability and hot-path rules.' }
    }
}

function New-ApiDocText {
    param([object]$Type, [string]$Owner, [switch]$Auto, [hashtable]$Git)
    $today = (Get-Date).ToString("yyyy-MM-dd")
    $summary = Get-JavaDocSummary -Text $Type.Text -DeclIndex $Type.DeclIndex
    $decl = Get-JavaDeclarationLine -Text $Type.Text -DeclIndex $Type.DeclIndex
    $imports = Get-JavaImports -Text $Type.Text
    $sig = Get-SignatureLines -Type $Type
    $constraint = Get-AutoConstraint -Owner $Owner

    $sb = New-Object System.Text.StringBuilder
    [void]$sb.AppendLine("---")
    [void]$sb.AppendLine("title: $($Type.Name)")
    [void]$sb.AppendLine("type: api")
    [void]$sb.AppendLine("status: current")
    [void]$sb.AppendLine("authority: current-reference")
    [void]$sb.AppendLine("owner: $Owner")
    [void]$sb.AppendLine("updated: $today")
    [void]$sb.AppendLine("source_rev: $($Git.Rev)")
    [void]$sb.AppendLine("source_dirty: $($Git.Dirty.ToString().ToLowerInvariant())")
    [void]$sb.AppendLine("source_of_truth:")
    [void]$sb.AppendLine("  - $($Type.Rel)")
    [void]$sb.AppendLine("supersedes: null")
    [void]$sb.AppendLine("superseded_by: null")
    [void]$sb.AppendLine("---")
    [void]$sb.AppendLine("")
    [void]$sb.AppendLine("# $($Type.Name)")
    [void]$sb.AppendLine("")
    if ($Auto) {
        [void]$sb.AppendLine("> Source-derived reference: ``$($Type.Rel)`` at ``$($Git.Rev)`` (dirty=$($Git.Dirty.ToString().ToLowerInvariant())).")
        [void]$sb.AppendLine("> Verify behavior against the source before treating this as a behavioral contract.")
        [void]$sb.AppendLine("")
        [void]$sb.AppendLine("<!-- docgen:auto -->")
        [void]$sb.AppendLine("")
        [void]$sb.AppendLine("## Responsibility")
        if ($summary -ne "") {
            [void]$sb.AppendLine($summary)
        }
        else {
            [void]$sb.AppendLine("Auto-extracted: ``$($Type.Name)`` is a public $($Type.Kind) in ``$($Type.Package)``. The source has no type-level Javadoc; use the declaration, fields, methods and callers as the contract.")
        }
        [void]$sb.AppendLine("")
        [void]$sb.AppendLine("## Role / Registration and Creation")
        [void]$sb.AppendLine("- Package: ``$($Type.Package)``")
        [void]$sb.AppendLine("- Kind: ``$($Type.Kind)``")
        [void]$sb.AppendLine("- Declaration: ``$decl``")
        [void]$sb.AppendLine("- Registration/lifecycle: see the declaration, related registries and callers; no separate registry was inferred by the generator.")
        [void]$sb.AppendLine("")
        [void]$sb.AppendLine("## Fields and Methods")
        [void]$sb.AppendLine("")
        if ($sig.Count -gt 1) {
            [void]$sb.AppendLine("````java")
            foreach ($s in $sig) { [void]$sb.AppendLine($s) }
            [void]$sb.AppendLine("````")
        }
        else {
            [void]$sb.AppendLine("No public/protected members were extracted; see the source.")
        }
        [void]$sb.AppendLine("")
        [void]$sb.AppendLine("## Dependencies")
        if ($imports.Count -gt 0) {
            foreach ($imp in ($imports | Select-Object -First 30)) { [void]$sb.AppendLine("- ``$imp``") }
        }
        else {
            [void]$sb.AppendLine("- No `newhorizon.*` / `mindustry.*` / `arc.*` imports were extracted.")
        }
        [void]$sb.AppendLine("")
        [void]$sb.AppendLine("## Constraints and Performance")
        [void]$sb.AppendLine($constraint)
        [void]$sb.AppendLine("")
    }
    else {
        [void]$sb.AppendLine("> Skeleton generated by ``Tools/docgen-run.ps1``. Fill the TODO sections, then run:")
        [void]$sb.AppendLine("> ``Tools/update-source-hash.ps1 Docs/API/$($Type.Name).md``.")
        [void]$sb.AppendLine("")
        [void]$sb.AppendLine("<!-- docgen:skeleton -->")
        [void]$sb.AppendLine("")
        [void]$sb.AppendLine("## Responsibility")
        [void]$sb.AppendLine("<!-- TODO: what this type is responsible for; what it is not responsible for. -->")
        [void]$sb.AppendLine("")
        [void]$sb.AppendLine("## Role / Registration and Creation")
        [void]$sb.AppendLine("<!-- TODO: how it is registered/created/loaded; lifecycle; who calls it. -->")
        [void]$sb.AppendLine("")
        [void]$sb.AppendLine("## Fields and Methods")
        [void]$sb.AppendLine("<!-- TODO: explain non-obvious fields and methods; do not paste the full source. -->")
        [void]$sb.AppendLine("")
        [void]$sb.AppendLine("## Dependencies")
        [void]$sb.AppendLine("<!-- TODO: key dependencies and upstream/downstream entry points. -->")
        [void]$sb.AppendLine("")
        [void]$sb.AppendLine("## Constraints and Performance")
        [void]$sb.AppendLine("<!-- TODO: client/server/headless constraints, save/network compatibility, hot-path rules. -->")
        [void]$sb.AppendLine("")
    }
    return $sb.ToString()
}

function Get-Owner {
    param([object]$Type)
    $best = $null
    $bestLen = -1
    if ($policy.PSObject.Properties.Name -contains 'ownerPathMap') {
        foreach ($entry in $policy.ownerPathMap) {
            $p = [string]$entry.prefix
            if ($Type.Rel.StartsWith($p, [System.StringComparison]::Ordinal) -and $p.Length -gt $bestLen) {
                $best = [string]$entry.owner
                $bestLen = $p.Length
            }
        }
    }
    if ($best) { return $best }
    foreach ($entry in $policy.ownerMap) {
        $p = [string]$entry.prefix
        if ($Type.Name.StartsWith($p, [System.StringComparison]::Ordinal) -and $p.Length -gt $bestLen) {
            $best = [string]$entry.owner
            $bestLen = $p.Length
        }
    }
    if ($best) { return $best }
    $rel = $Type.Rel
    if ($rel -match '^src/newhorizon/content/') { return "content" }
    if ($rel -match '^src/newhorizon/expand/net/') { return "net" }
    if ($rel -match '^src/newhorizon/expand/ability/') { return "unit" }
    if ($rel -match '^src/newhorizon/expand/entities/') { return "unit" }
    if ($rel -match '^src/newhorizon/expand/bullets/') { return "content" }
    if ($rel -match '^src/newhorizon/expand/block/') { return "block" }
    if ($rel -match '^src/newhorizon/expand/units/') { return "unit" }
    if ($rel -match '^src/newhorizon/expand/(game|logic)/') { return "event" }
    if ($rel -match '^src/newhorizon/(NHUI|NHSetting)\.java$' -or $rel -match '^src/newhorizon/util/ui/') { return "ui" }
    if ($rel -match '^src/newhorizon/(content/NHShaders|content/NHPostProcess|content/FxPresets|content/FxBuilder|content/NHParticleStreams)\.java$' -or $rel -match '^src/newhorizon/(expand/draw|expand/graphics|expand/weather|util/graphic)/') { return "graphics" }
    if ($rel -match 'DebugFunc\.java$') { return "debug" }
    return "project"
}

function Write-ApiDoc {
    param([object]$Type, [string]$Owner, [object[]]$AllTypes, [hashtable]$Git, [switch]$Auto, [switch]$Dry, [switch]$Force)
    if (-not (Test-Path -LiteralPath $apiDir)) { New-Item -ItemType Directory -Path $apiDir | Out-Null }
    $fileName = Get-ApiDocFileName -Type $Type -AllTypes $AllTypes
    $docPath = Join-Path $apiDir $fileName
    if ((Test-Path -LiteralPath $docPath) -and -not $Force) {
        Write-Host "SKIP  Docs/API/$fileName exists ($($Type.Rel))" -ForegroundColor DarkGray
        return $false
    }
    if ($Dry) {
        Write-Host "DRY   would create Docs/API/$fileName <- $($Type.Rel)" -ForegroundColor Gray
        return $true
    }
    $text = New-ApiDocText -Type $Type -Owner $Owner -Auto:$Auto -Git $Git
    [System.IO.File]::WriteAllText($docPath, $text, (New-Object System.Text.UTF8Encoding($false)))
    Write-Host "WRITE Docs/API/$fileName <- $($Type.Rel) [owner=$Owner]" -ForegroundColor Green
    return $true
}

function Resolve-Type {
    param([string]$Target)
    $all = Get-AllTypes
    $pathCandidate = if ([System.IO.Path]::IsPathRooted($Target)) { $Target } else { Join-Path $root $Target }
    if (Test-Path -LiteralPath $pathCandidate -PathType Leaf) {
        $info = @(Get-JavaInfo -File $pathCandidate)
        if ($info.Count -eq 0) { throw "no public top-level type found in: $Target" }
        return $info[0]
    }
    $matches = @($all | Where-Object { $_.Name -eq $Target })
    if ($matches.Count -eq 0) { throw "type not found: $Target" }
    if ($matches.Count -gt 1) {
        $paths = ($matches | ForEach-Object { $_.Rel }) -join ", "
        throw "ambiguous type '$Target' found in: $paths"
    }
    return $matches[0]
}

$cmd = $DocgenArgs[0]
$rest = @()
if ($DocgenArgs.Count -gt 1) { $rest = $DocgenArgs[1..($DocgenArgs.Count - 1)] }

switch ($cmd) {
    "new" {
        $target = $null
        $ownerOverride = $null
        $force = $false
        $dry = $false
        $auto = $false
        for ($i = 0; $i -lt $rest.Count; $i++) {
            $a = $rest[$i]
            if ($a -eq "-Owner" -or $a -eq "--owner") { $i++; $ownerOverride = $rest[$i]; continue }
            if ($a -eq "--force") { $force = $true; continue }
            if ($a -eq "--dry") { $dry = $true; continue }
            if ($a -eq "--auto") { $auto = $true; continue }
            if (-not $target) { $target = $a }
        }
        if (-not $target) { Write-Host "usage: docgen-run.ps1 new <java path|Type> [-Owner <owner>] [--auto] [--force] [--dry]" -ForegroundColor Yellow; exit 2 }
        try { $type = Resolve-Type -Target $target } catch { Write-Host "ERROR: $($_.Exception.Message)" -ForegroundColor Red; exit 1 }
        $owner = if ($ownerOverride) { $ownerOverride } else { Get-Owner -Type $type }
        $all = Get-AllTypes
        $git = Get-GitSnapshot
        [void](Write-ApiDoc -Type $type -Owner $owner -AllTypes $all -Git $git -Auto:$auto -Dry:$dry -Force:$force)
        exit 0
    }
    "new-all" {
        $dry = $rest -contains "--dry"
        $auto = $rest -contains "--auto"
        $force = $rest -contains "--force"
        $limit = 0
        for ($i = 0; $i -lt $rest.Count; $i++) {
            if ($rest[$i] -eq "--limit" -and ($i + 1) -lt $rest.Count) { $limit = [int]$rest[$i + 1] }
        }
        $existing = Get-ExistingApiSources
        $all = Get-AllTypes
        $missing = @($all | Where-Object { -not $existing.ContainsKey($_.Rel.ToLowerInvariant()) })
        Write-Host "public types=$($all.Count) existing docs=$($existing.Count) missing=$($missing.Count) auto=$auto"
        $git = Get-GitSnapshot
        $count = 0
        foreach ($t in $missing) {
            if ($limit -gt 0 -and $count -ge $limit) { break }
            [void](Write-ApiDoc -Type $t -Owner (Get-Owner -Type $t) -AllTypes $all -Git $git -Auto:$auto -Dry:$dry -Force:$force)
            $count++
        }
        Write-Host "processed=$count" -ForegroundColor Cyan
        exit 0
    }
    "pending" {
        if (-not (Test-Path -LiteralPath $apiDir)) { Write-Host "Docs/API not found; pending=0"; exit 0 }
        $pending = New-Object System.Collections.Generic.List[string]
        foreach ($f in Get-ChildItem -LiteralPath $apiDir -Filter "*.md" -File) {
            if ($f.Name -ieq "README.md") { continue }
            $text = [System.IO.File]::ReadAllText($f.FullName, (New-Object System.Text.UTF8Encoding($false)))
            if ($text.Contains("<!-- docgen:skeleton -->")) { $pending.Add($f.Name) }
        }
        Write-Host "pending=$($pending.Count)" -ForegroundColor Cyan
        foreach ($p in $pending) { Write-Host "  $p" }
        exit 0
    }
    "coverage" {
        $existing = Get-ExistingApiSources
        $all = Get-AllTypes
        $missing = @($all | Where-Object { -not $existing.ContainsKey($_.Rel.ToLowerInvariant()) })
        $listN = 0
        $fail = $rest -contains "--fail"
        for ($i = 0; $i -lt $rest.Count; $i++) {
            if ($rest[$i] -eq "--list" -and ($i + 1) -lt $rest.Count) { $listN = [int]$rest[$i + 1] }
        }
        Write-Host ("coverage: public types={0} documented={1} missing={2}" -f $all.Count, ($all.Count - $missing.Count), $missing.Count) -ForegroundColor Cyan
        if ($listN -gt 0) {
            foreach ($t in ($missing | Select-Object -First $listN)) { Write-Host "  $($t.Name) <- $($t.Rel)" }
        }
        if ($fail -and $missing.Count -gt 0) { exit 1 }
        exit 0
    }
    "owners" {
        $existing = Get-ExistingApiSources
        $all = Get-AllTypes
        $changed = 0
        $checked = 0
        foreach ($t in $all) {
            $doc = $existing[$t.Rel.ToLowerInvariant()]
            if (-not $doc) { continue }
            $checked++
            $owner = Get-Owner -Type $t
            $text = [System.IO.File]::ReadAllText($doc, (New-Object System.Text.UTF8Encoding($false)))
            try { $fm = Get-FrontMatter -Lines @($text -split "`n") } catch { continue }
            $current = if ($fm.Data.ContainsKey("owner")) { [string]$fm.Data["owner"] } else { "" }
            if ($current -ne $owner) {
                if (Set-DocFieldValue -Path $doc -Field "owner" -Value $owner) {
                    Write-Host ("OWNER {0} : {1} -> {2}" -f (Split-Path -Leaf $doc), $current, $owner) -ForegroundColor Green
                    $changed++
                }
            }
        }
        Write-Host "owners: checked=$checked changed=$changed" -ForegroundColor Cyan
        exit 0
    }
    "signatures" {
        if ($rest.Count -lt 1) { Write-Host "usage: docgen-run.ps1 signatures <java path|Type>" -ForegroundColor Yellow; exit 2 }
        try { $type = Resolve-Type -Target $rest[0] } catch { Write-Host "ERROR: $($_.Exception.Message)" -ForegroundColor Red; exit 1 }
        Write-Host "// $($type.Package).$($type.Name) [$($type.Kind)] <- $($type.Rel)"
        foreach ($s in (Get-SignatureLines -Type $type)) { Write-Host $s }
        exit 0
    }
    default {
        Write-Host "unknown command: $cmd" -ForegroundColor Red
        Write-Host "usage: docgen-run.ps1 new|new-all|pending|coverage|signatures ..." -ForegroundColor Yellow
        exit 2
    }
}
