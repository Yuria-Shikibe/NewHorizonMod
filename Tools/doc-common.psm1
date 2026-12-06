# doc-common.psm1 - Shared helpers for the New Horizon doc governance toolchain.
#
# Single implementation of: normalized SHA256 (source_hash), front matter parse/merge,
# source_of_truth resolution and doc policy loading. Used by update-source-hash.ps1,
# verify-doc-freshness.ps1, verify-doc-format.ps1 and verify-arch-rules.ps1 so every
# consumer shares the same byte-for-byte semantics.
#
# Normalization contract:
#   0. strip UTF-8 BOM (EF BB BF)
#   1. normalize CRLF/CR -> LF
#   2. trim trailing whitespace per line and trailing blank lines
#   3. everything else preserved verbatim (no formatting); final text ends with LF

Set-StrictMode -Version Latest

$ErrorActionPreference = "Stop"

function Get-DocRoot {
    # Repo root = parent of the Tools/ directory.
    $root = (Resolve-Path (Join-Path $PSScriptRoot "..")).Path
    return $root
}

function Get-FileEol {
    param([string]$Text)
    if ($Text.Contains("`r`n")) { return "`r`n" }
    return "`n"
}

function Get-RelativePathCore {
    param([string]$Base2, [string]$Path2)
    if (-not ($Base2.EndsWith("/") -or $Base2.EndsWith("\"))) { $Base2 = $Base2 + [System.IO.Path]::DirectorySeparatorChar }
    $b = [System.Uri]::new($Base2)
    $p = [System.Uri]::new($Path2)
    return [System.Uri]::UnescapeDataString($b.MakeRelativeUri($p).ToString())
}

function Get-NormalizedSourceHash {
    <#
    .SYNOPSIS
      Compute the canonical source_hash for a Java source file (see module header).
    #>
    param([string]$Path)
    if (-not (Test-Path -LiteralPath $Path)) {
        throw "source file not found: $Path"
    }
    $bytes = [System.IO.File]::ReadAllBytes($Path)

    # 0. strip UTF-8 BOM
    if ($bytes.Length -ge 3 -and $bytes[0] -eq 0xEF -and $bytes[1] -eq 0xBB -and $bytes[2] -eq 0xBF) {
        $bytes = [byte[]]$bytes[3..($bytes.Length - 1)]
    }

    $text = [System.Text.Encoding]::UTF8.GetString($bytes)

    # 1. normalize line endings
    $text = $text.Replace("`r`n", "`n").Replace("`r", "`n")

    # 2. trim trailing whitespace per line, drop trailing blank lines, force final LF
    $sb = New-Object System.Text.StringBuilder
    foreach ($line in ($text -split "`n")) {
        [void]$sb.Append($line.TrimEnd(" ", "`t"))
        [void]$sb.Append("`n")
    }
    $normalized = $sb.ToString().TrimEnd("`n") + "`n"

    $sha = [System.Security.Cryptography.SHA256]::Create()
    $hashBytes = $sha.ComputeHash([System.Text.Encoding]::UTF8.GetBytes($normalized))
    $hex = ($hashBytes | ForEach-Object { $_.ToString("x2") }) -join ""
    $sha.Dispose()
    return $hex
}

function Get-FrontMatter {
    <#
    .SYNOPSIS
      Parse the YAML front matter of a markdown file.
    .DESCRIPTION
      Returns a hashtable where scalar keys map to strings and block list keys
      (indented "- item" lines) map to string arrays. Also returns the closing index.
    #>
    param(
        [string[]]$Lines,
        [switch]$IncludeRaw
    )
    $fm = @{}
    if ($Lines.Count -lt 2) { throw "front matter block required (missing '---' header)" }
    if ($Lines[0].Trim() -ne "---") { throw "front matter block required (first line must be '---')" }

    $end = -1
    for ($i = 1; $i -lt $Lines.Count; $i++) {
        if ($Lines[$i].Trim() -eq "---") { $end = $i; break }
    }
    if ($end -lt 0) { throw "unterminated front matter block (missing closing '---')" }

    $currentKey = $null
    for ($i = 1; $i -lt $end; $i++) {
        $line = $Lines[$i]
        if ($line -match '^([A-Za-z0-9_]+):\s*(.*)$') {
            $currentKey = $Matches[1]
            $val = $Matches[2].Trim()
            if ($val -eq "") {
                $fm[$currentKey] = New-Object System.Collections.ArrayList
            }
            else {
                $fm[$currentKey] = $val
                $currentKey = $null
            }
        }
        elseif ($line -match '^\s+-\s+(.+)$' -and $null -ne $currentKey) {
            [void]$fm[$currentKey].Add($Matches[1].Trim())
        }
        else {
            $currentKey = $null
        }
    }
    return @{
        Data       = $fm
        EndIndex   = $end
        RawHeader  = (,$Lines[0..$end])
    }
}

function Get-PrimarySourceOfTruth {
    <#
    .SYNOPSIS
      Resolve the single primary source_of_truth entry of a front matter map.
    #>
    param($FrontMatter)
    if (-not $FrontMatter.ContainsKey("source_of_truth")) { return $null }
    $sot = $FrontMatter["source_of_truth"]
    if ($sot -is [System.Collections.IList]) {
        if ($sot.Count -eq 0) { return $null }
        return [string]$sot[0]
    }
    return [string]$sot
}

function Merge-FrontMatterField {
    <#
    .SYNOPSIS
      Set a scalar front matter field, inserting or replacing its line. Preserves
      the detected file EOL and everything outside the front matter block.
    #>
    param(
        [string]$Text,
        [string]$Field,
        [string]$Value
    )
    $eol = Get-FileEol $Text
    $text = $Text.Replace("`r`n", "`n").Replace("`r", "`n")
    $lines = @($text -split "`n")

    $fm = Get-FrontMatter -Lines $lines
    $end = $fm.EndIndex

    $re = ('^' + [regex]::Escape($Field) + ':\s*(.*)$')
    $found = $null
    for ($i = 1; $i -le $end; $i++) {
        $line = $lines[$i]
        if ($line -match '^[^\s]') {
            if ($line -match $re) { $found = $i; break }
        }
    }

    if ($null -ne $found) {
        $lines[$found] = "${Field}: ${Value}"
    }
    else {
        $insertAfter = $null
        for ($i = 1; $i -lt $end; $i++) {
            if ($lines[$i] -match '^updated:\s*') { $insertAfter = $i }
        }
        $insert = if ($null -ne $insertAfter) { $insertAfter } else { ($end - 1) }
        $toInsert = @($lines[0..$insert]) + @("${Field}: ${Value}") + @($lines[($insert + 1)..($lines.Count - 1)])
        $lines = $toInsert
    }

    $joined = ($lines -join "`n")
    if ($eol -eq "`r`n") { $joined = $joined.Replace("`n", "`r`n") }
    return $joined
}

function Set-DocFieldValue {
    <#
    .SYNOPSIS
      Set a scalar front matter field on a doc file and persist it (UTF-8 no BOM,
      file EOL preserved). Returns $true if the file changed.
    #>
    param(
        [string]$Path,
        [string]$Field,
        [string]$Value
    )
    $text = [System.IO.File]::ReadAllText($Path, (New-Object System.Text.UTF8Encoding($false)))
    $newText = Merge-FrontMatterField -Text $text -Field $Field -Value $Value
    if ($newText -eq $text) { return $false }
    [System.IO.File]::WriteAllText($Path, $newText, (New-Object System.Text.UTF8Encoding($false)))
    return $true
}

function Import-DocPolicy {
    param([string]$PolicyPath)
    if (-not (Test-Path -LiteralPath $PolicyPath)) { throw "policy file not found: $PolicyPath" }
    $raw = Get-Content -LiteralPath $PolicyPath -Raw
    return ($raw | ConvertFrom-Json)
}

function Test-Hex64 {
    param([string]$Value)
    return ($Value -match '^[0-9a-f]{64}$')
}

function Get-ActiveDocFiles {
    <#
    .SYNOPSIS
      Enumerate active markdown docs under Docs/ (excludes archived/history and README).
    #>
    param([string]$Root)
    $docsRoot = Join-Path $Root "Docs"
    if (-not (Test-Path -LiteralPath $docsRoot)) { return @() }
    $files = New-Object System.Collections.Generic.List[string]
    Get-ChildItem -LiteralPath $docsRoot -Recurse -Filter "*.md" -File | ForEach-Object {
        $rel = (Get-RelativePathCore $Root $_.FullName).Replace("\", "/")
        if ($rel -match '^Docs/(archived|history|reference)/') { return }
        if ($_.Name -ieq "README.md") { return }
        $files.Add($_.FullName)
    }
    return $files
}

Export-ModuleMember -Function Get-DocRoot, Get-FileEol, Get-RelativePathCore, Get-NormalizedSourceHash, `
    Get-FrontMatter, Get-PrimarySourceOfTruth, Merge-FrontMatterField, Set-DocFieldValue, `
    Import-DocPolicy, Test-Hex64, Get-ActiveDocFiles
