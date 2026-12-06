# verify-compile.ps1 - Gradle compile gate with the machine-local Gradle user home.
#
# Default: E:\project\gradle (avoids writing caches to C:). Override with -GradleUserHome.
# Exit codes: 0 = build success; otherwise Gradle's exit code; 2 = setup error.
param(
    [string]$GradleUserHome = "E:\project\gradle",
    [string[]]$Tasks = @("compileJava")
)

$ErrorActionPreference = "Stop"
$root = (Resolve-Path (Join-Path $PSScriptRoot "..")).Path
$gradlew = Join-Path $root "gradlew.bat"
if (-not (Test-Path -LiteralPath $gradlew)) { Write-Host "gradlew.bat not found: $gradlew" -ForegroundColor Red; exit 2 }
if ($GradleUserHome -and (Test-Path -LiteralPath $GradleUserHome)) {
    $env:GRADLE_USER_HOME = $GradleUserHome
}
Write-Host "GRADLE_USER_HOME=$env:GRADLE_USER_HOME" -ForegroundColor Gray
& $gradlew -p $root @Tasks --console=plain
exit $LASTEXITCODE
