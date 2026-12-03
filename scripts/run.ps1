# Compiles the project and runs the AssignmentTwo demonstration.

. "$PSScriptRoot\Find-Jdk.ps1"

$projectRoot = Split-Path $PSScriptRoot -Parent
$jdk = Find-JdkPath

if (-not $jdk) {
    Write-Host "No JDK found. Install a JDK (17 or later is recommended) and try again." -ForegroundColor Red
    exit 1
}

& (Join-Path $PSScriptRoot "build.ps1")
if ($LASTEXITCODE -ne 0) {
    exit $LASTEXITCODE
}

# Run from the project root so data\park-backup.txt is created in the project.
Set-Location $projectRoot

$java = Join-Path $jdk "bin\java.exe"
& $java "-Dfile.encoding=UTF-8" -cp (Join-Path $projectRoot "out") AssignmentTwo
exit $LASTEXITCODE
