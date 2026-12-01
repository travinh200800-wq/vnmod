param(
    [string[]]$Targets = @(),
    [string]$Loader = "",
    [string]$McVersion = ""
)

$ErrorActionPreference = "Stop"
$Targets = @($Targets | ForEach-Object { $_ -split ',' } | ForEach-Object { $_.Trim() } | Where-Object { $_ })
$RepoRoot = (Resolve-Path (Join-Path $PSScriptRoot "..\..")).Path
Set-Location $RepoRoot

if (-not $env:JAVA_HOME -or -not (Test-Path $env:JAVA_HOME)) {
    if (Test-Path "C:\Users\CONDOI\.jdks\openjdk-25.0.2") {
        $env:JAVA_HOME = "C:\Users\CONDOI\.jdks\openjdk-25.0.2"
    }
}

$Available = Get-ChildItem (Join-Path $RepoRoot "versions") -Directory | Sort-Object Name | ForEach-Object { $_.Name }
if ($Targets.Count -eq 0) {
    $Filtered = $Available | Where-Object {
        ($_ -notmatch '-forge$' -or $false) -and
        ($Loader -eq "" -or $_ -like "*-$Loader") -and
        ($McVersion -eq "" -or $_ -like "$McVersion-*")
    }
    Write-Host "=== CHON TARGET DE CHAY CLIENT (runClient) ===" -ForegroundColor Cyan
    Write-Host "(Luu y: Fabric & NeoForge ho tro runClient truc tiep tu Gradle)"
    $ClientCapable = $Available | Where-Object { $_ -notlike "*-forge" }
    for ($i = 0; $i -lt $ClientCapable.Count; $i++) {
        Write-Host ("[{0,2}] {1}" -f ($i + 1), $ClientCapable[$i])
    }
    $raw = Read-Host "Nhap cac so cach nhau boi dau phay (vd: 1,5,12) hoac ten target (vd: 1.21.11-neoforge,26.3-fabric)"
    if ($raw -match '^\d+(,\s*\d+)*$') {
        $Targets = $raw -split ',' | ForEach-Object { $ClientCapable[[int]$_.Trim() - 1] }
    } else {
        $Targets = $raw -split ',' | ForEach-Object { $_.Trim() } | Where-Object { $_ }
    }
}

foreach ($t in $Targets) {
    Write-Host ""
    Write-Host ">>> Dang khoi chay client cho :$t:runClient (dong cua so game de chuyen sang ban tiep theo)..." -ForegroundColor Green
    & .\gradlew.bat ":$t:runClient" --no-daemon
}
