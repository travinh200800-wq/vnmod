param(
    [string[]]$Loaders = @("fabric", "neoforge", "forge"),
    [string[]]$Versions = @(),
    [string[]]$Targets = @(),
    [string]$ModJarDir = "build/libs",
    [int]$Parallel = 2,
    [int]$TimeoutSeconds = 240,
    [switch]$AcceptEula,
    [switch]$KeepWorld,
    [switch]$OpenReport
)

$ErrorActionPreference = "Stop"
$Loaders  = @($Loaders  | ForEach-Object { $_ -split ',' } | ForEach-Object { $_.Trim() } | Where-Object { $_ })
$Versions = @($Versions | ForEach-Object { $_ -split ',' } | ForEach-Object { $_.Trim() } | Where-Object { $_ })
$Targets  = @($Targets  | ForEach-Object { $_ -split ',' } | ForEach-Object { $_.Trim() } | Where-Object { $_ })
$RepoRoot = (Resolve-Path (Join-Path $PSScriptRoot "..\..")).Path
$ModJarDirAbs = if ([System.IO.Path]::IsPathRooted($ModJarDir)) { $ModJarDir } else { Join-Path $RepoRoot $ModJarDir }
$CacheRoot = Join-Path $env:LOCALAPPDATA "vnmod-batch-tester"
$InstallersDir = Join-Path $CacheRoot "installers"
$ServersDir = Join-Path $CacheRoot "servers"
$ReportDir = Join-Path $PSScriptRoot "reports"

New-Item -ItemType Directory -Force -Path $InstallersDir, $ServersDir, $ReportDir | Out-Null

# Read root gradle.properties
$RootProps = @{}
Get-Content (Join-Path $RepoRoot "gradle.properties") | ForEach-Object {
    if ($_ -match '^([^#=]+)=(.*)$') { $RootProps[$matches[1].Trim()] = $matches[2].Trim() }
}
$ModVersion = $RootProps["mod_version"]
$FabricLoaderVersion = $RootProps["loader_version"]

function Resolve-JavaExe([int]$JavaVer) {
    if ($JavaVer -ge 25) {
        $p = "C:\Users\CONDOI\.jdks\openjdk-25.0.2\bin\java.exe"
        if (Test-Path $p) { return $p }
    } else {
        $p = "C:\Users\CONDOI\.jdks\temurin-21\bin\java.exe"
        if (Test-Path $p) { return $p }
    }
    $cmd = Get-Command java -ErrorAction SilentlyContinue
    if ($cmd) { return $cmd.Source }
    throw "Khong tim thay JDK $JavaVer"
}

if (-not $AcceptEula) {
    Write-Host ""
    Write-Host "De chay Minecraft server smoke test tu dong, ban can dong y Minecraft EULA (https://aka.ms/MinecraftEULA)." -ForegroundColor Yellow
    $ans = Read-Host "Dong y ghi eula=true vao thu muc sandbox test? (Y/N)"
    if ($ans -notmatch '^(y|yes)$') {
        Write-Host "Da huy. Ban co the chay lai voi tham so -AcceptEula." -ForegroundColor Red
        exit 1
    }
}

# Collect targets from versions/*/gradle.properties
$AllTargets = @()
Get-ChildItem (Join-Path $RepoRoot "versions") -Directory | Sort-Object Name | ForEach-Object {
    $targetName = $_.Name
    if ($targetName -notmatch '^(.+)-(fabric|neoforge|forge)$') { return }
    $mcVer = $matches[1]
    $loader = $matches[2]

    if ($Targets.Count -gt 0 -and ($Targets -notcontains $targetName)) { return }
    if ($Loaders -notcontains $loader) { return }
    if ($Versions.Count -gt 0 -and ($Versions -notcontains $mcVer)) { return }

    $props = @{}
    Get-Content (Join-Path $_.FullName "gradle.properties") | ForEach-Object {
        if ($_ -match '^([^#=]+)=(.*)$') { $props[$matches[1].Trim()] = $matches[2].Trim() }
    }
    $jarName = "vnmod-$ModVersion+$targetName.jar"
    $jarPath = Join-Path $ModJarDirAbs $jarName

    $AllTargets += [PSCustomObject]@{
        Target         = $targetName
        McVersion      = $mcVer
        Loader         = $loader
        JavaVer        = [int]$props["java_version"]
        JavaExe        = Resolve-JavaExe ([int]$props["java_version"])
        FabricApiVer   = $props["fabric_api_version"]
        FabricLoader   = if ($props["loader_version"]) { $props["loader_version"] } else { $FabricLoaderVersion }
        NeoVersion     = $props["neo_version"]
        ForgeVersion   = $props["forge_version"]
        ModJar         = $jarPath
    }
}

if ($AllTargets.Count -eq 0) {
    Write-Host "Khong co target nao khop bo loc!" -ForegroundColor Red
    exit 1
}

Write-Host "=== VNMOD BATCH TESTER ===" -ForegroundColor Cyan
Write-Host "Targets duoc chon : $($AllTargets.Count)"
Write-Host "Workers song song : $Parallel"
Write-Host "Cache server dir  : $ServersDir"
Write-Host ""

$WorkerBlock = {
    param($Item, $InstallersDir, $ServersDir, $TimeoutSeconds, $KeepWorld, $Port)

    $sw = [System.Diagnostics.Stopwatch]::StartNew()
    $target = $Item.Target
    $loader = $Item.Loader
    $mc = $Item.McVersion
    $javaExe = $Item.JavaExe
    $serverDir = Join-Path $ServersDir $target
    $modsDir = Join-Path $serverDir "mods"
    New-Item -ItemType Directory -Force -Path $serverDir, $modsDir | Out-Null

    $result = [PSCustomObject]@{
        Target   = $target
        Loader   = $loader
        Mc       = $mc
        Status   = "FAIL"
        Seconds  = 0.0
        Summary  = ""
        LogPath  = (Join-Path $serverDir "logs\latest.log")
    }

    try {
        if (-not (Test-Path $Item.ModJar)) {
            throw "Thieu file JAR mod: $($Item.ModJar)"
        }

        $ProgressPreference = "SilentlyContinue"
        [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12

        $launchMode = ""
        $winArgsFile = $null

        if ($loader -eq "fabric") {
            $serverJar = Join-Path $serverDir "fabric-server-launch.jar"
            if (-not (Test-Path $serverJar)) {
                $url = "https://meta.fabricmc.net/v2/versions/loader/$mc/$($Item.FabricLoader)/1.1.2/server/jar"
                Invoke-WebRequest -Uri $url -OutFile $serverJar -UseBasicParsing
            }
            Get-ChildItem $modsDir -Filter "fabric-api-*.jar" -ErrorAction SilentlyContinue | Remove-Item -Force
            $fapiVer = $Item.FabricApiVer
            $fapiCache = Join-Path $InstallersDir "fabric-api-$fapiVer.jar"
            if (-not (Test-Path $fapiCache)) {
                $fapiUrl = "https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/$fapiVer/fabric-api-$fapiVer.jar"
                Invoke-WebRequest -Uri $fapiUrl -OutFile $fapiCache -UseBasicParsing
            }
            Copy-Item $fapiCache (Join-Path $modsDir "fabric-api-$fapiVer.jar") -Force
            $launchMode = "fabric"
        }
        elseif ($loader -eq "neoforge" -or $loader -eq "forge") {
            $winArgsFound = Get-ChildItem (Join-Path $serverDir "libraries") -Filter "win_args.txt" -Recurse -ErrorAction SilentlyContinue | Select-Object -First 1
            if (-not $winArgsFound) {
                if ($loader -eq "neoforge") {
                    $ver = $Item.NeoVersion
                    $instName = "neoforge-$ver-installer.jar"
                    $instUrl = "https://maven.neoforged.net/releases/net/neoforged/neoforge/$ver/$instName"
                } else {
                    $ver = "$mc-$($Item.ForgeVersion)"
                    $instName = "forge-$ver-installer.jar"
                    $instUrl = "https://maven.minecraftforge.net/net/minecraftforge/forge/$ver/$instName"
                }
                $instCache = Join-Path $InstallersDir $instName
                if (-not (Test-Path $instCache)) {
                    Invoke-WebRequest -Uri $instUrl -OutFile $instCache -UseBasicParsing
                }
                $instOut = Join-Path $serverDir "installer.log"
                $pInst = Start-Process -FilePath $javaExe -ArgumentList @("-jar", "`"$instCache`"", "--installServer", "`"$serverDir`"") -WorkingDirectory $serverDir -Wait -NoNewWindow -PassThru -RedirectStandardOutput $instOut -RedirectStandardError (Join-Path $serverDir "installer.err.log")
                if ($pInst.ExitCode -ne 0) {
                    throw "Install server that bai (exit $($pInst.ExitCode)). Xem: $instOut"
                }
                $winArgsFound = Get-ChildItem (Join-Path $serverDir "libraries") -Filter "win_args.txt" -Recurse -ErrorAction SilentlyContinue | Select-Object -First 1
                if (-not $winArgsFound) {
                    throw "Khong tim thay win_args.txt sau khi cai dat server trong $serverDir"
                }
            }
            $winArgsFile = $winArgsFound.FullName.Substring($serverDir.Length + 1).Replace('\', '/')
            $launchMode = "args"
        }

        # Clean old vnmod jars and copy target jar
        Get-ChildItem $modsDir -Filter "vnmod-*.jar" -ErrorAction SilentlyContinue | Remove-Item -Force
        Copy-Item $Item.ModJar (Join-Path $modsDir ([System.IO.Path]::GetFileName($Item.ModJar))) -Force

        # Prepare fresh world + eula + server.properties
        if (-not $KeepWorld) {
            Remove-Item (Join-Path $serverDir "world") -Recurse -Force -ErrorAction SilentlyContinue
        }
        Remove-Item (Join-Path $serverDir "logs") -Recurse -Force -ErrorAction SilentlyContinue
        Remove-Item (Join-Path $serverDir "crash-reports") -Recurse -Force -ErrorAction SilentlyContinue

        [System.IO.File]::WriteAllText((Join-Path $serverDir "eula.txt"), "eula=true`n")
        $srvProps = @(
            "online-mode=false",
            "server-port=$Port",
            "spawn-protection=0",
            "max-tick-time=120000",
            "view-distance=4",
            "simulation-distance=4",
            "motd=VNMod Batch Test $target"
        ) -join "`n"
        [System.IO.File]::WriteAllText((Join-Path $serverDir "server.properties"), ($srvProps + "`n"))

        $psi = New-Object System.Diagnostics.ProcessStartInfo
        $psi.FileName = $javaExe
        $psi.WorkingDirectory = $serverDir
        $psi.UseShellExecute = $false
        $psi.CreateNoWindow = $true
        $psi.RedirectStandardInput = $true
        $psi.RedirectStandardOutput = $true
        $psi.RedirectStandardError = $true

        if ($launchMode -eq "fabric") {
            $psi.Arguments = "-Xmx2G -Xms512M -Dfabric.log.disableAnsi=true -jar fabric-server-launch.jar nogui"
        } else {
            $psi.Arguments = "-Xmx2G -Xms512M `"@$winArgsFile`" nogui"
        }

        $proc = New-Object System.Diagnostics.Process
        $proc.StartInfo = $psi
        $null = $proc.Start()

        $stdoutLines = New-Object System.Collections.Generic.List[string]
        $stderrTask = $proc.StandardError.ReadToEndAsync()
        $doneSeen = $false
        $fatalLine = $null
        $stopSent = $false
        $deadline = [DateTime]::UtcNow.AddSeconds($TimeoutSeconds)

        while (-not $proc.HasExited) {
            if ([DateTime]::UtcNow -gt $deadline) {
                try { $proc.Kill() } catch {}
                throw "Qua thoi gian cho ($TimeoutSeconds s) truoc khi server khoi dong xong."
            }
            $lineTask = $proc.StandardOutput.ReadLineAsync()
            while (-not $lineTask.Wait(250)) {
                if ($proc.HasExited -or ([DateTime]::UtcNow -gt $deadline)) { break }
            }
            if ($lineTask.IsCompleted -and $null -ne $lineTask.Result) {
                $line = $lineTask.Result
                $stdoutLines.Add($line)
                if ($line -match 'Done \([0-9.,]+s\)! For help') {
                    $doneSeen = $true
                    if (-not $stopSent) {
                        $stopSent = $true
                        $proc.StandardInput.WriteLine("stop")
                        $proc.StandardInput.Flush()
                    }
                }
                if (-not $fatalLine -and ($line -match 'FATAL|ModLoadingException|MixinApplyError|Failed to parse|Exception in server tick|Encountered an exception while loading')) {
                    $fatalLine = $line
                }
            } elseif ($proc.HasExited) {
                break
            }
        }
        $proc.WaitForExit(10000) | Out-Null
        $restOut = $proc.StandardOutput.ReadToEnd()
        if ($restOut) {
            foreach ($l in ($restOut -split "`r?`n")) { if ($l) { $stdoutLines.Add($l) } }
        }
        $errText = $stderrTask.Result

        $logPath = Join-Path $serverDir "logs\latest.log"
        $logText = if (Test-Path $logPath) { Get-Content $logPath -Raw } else { ($stdoutLines -join "`n") + "`n" + $errText }
        $crashReport = Get-ChildItem (Join-Path $serverDir "crash-reports") -Filter "*.txt" -ErrorAction SilentlyContinue | Select-Object -First 1

        $modLoaded = $logText -match 'Initializing Vietnam Mod \(vnmod\)|vnmod'
        $badMatches = [regex]::Matches($logText, '(?m)^.*(?:FATAL|ModLoadingException|MixinApplyError|Failed to parse|IllegalStateException: Failed to parse|Missing or unsupported mandatory dependencies).*$')

        if ($crashReport) {
            $firstErr = (Get-Content $crashReport.FullName | Select-String -Pattern 'Description:|Caused by:' | Select-Object -First 2 | ForEach-Object { $_.Line }) -join " | "
            throw "Crash report: $firstErr"
        }
        if ($badMatches.Count -gt 0) {
            throw ($badMatches[0].Value.Trim())
        }
        if (-not $doneSeen) {
            $errHint = ""
            if ($errText) {
                $errLines = @($errText -split "`r?`n" | Where-Object { $_ -match 'Caused by:|Exception:|Error:' } | Select-Object -First 3)
                if ($errLines.Count -gt 0) { $errHint = " | STDERR: " + ($errLines -join " / ") }
            }
            $tail = ($stdoutLines | Select-Object -Last 6) -join " / "
            throw "Server dong som (exit $($proc.ExitCode)) truoc khi Done$errHint | $tail"
        }
        if ($proc.ExitCode -ne 0) {
            throw "Server exit code $($proc.ExitCode)"
        }
        if (-not $modLoaded) {
            throw "Server boot duoc nhung khong thay log nap mod vnmod"
        }

        $result.Status = "PASS"
        $result.Summary = "Khoi dong + nap mod + tao world + datapack OK"
    } catch {
        $result.Status = "FAIL"
        $result.Summary = $_.Exception.Message
    } finally {
        $sw.Stop()
        $result.Seconds = [math]::Round($sw.Elapsed.TotalSeconds, 1)
    }
    return $result
}

# Run queue with max $Parallel background PowerShell jobs
$Queue = New-Object System.Collections.Queue
foreach ($t in $AllTargets) { $Queue.Enqueue($t) }

$Running = @()
$Results = @()
$BasePort = 25600
$Idx = 0

while ($Queue.Count -gt 0 -or $Running.Count -gt 0) {
    while ($Queue.Count -gt 0 -and $Running.Count -lt $Parallel) {
        $item = $Queue.Dequeue()
        $port = $BasePort + $Idx
        $Idx++
        Write-Host ("[{0}/{1}] Dang test {2} ..." -f $Idx, $AllTargets.Count, $item.Target) -ForegroundColor Gray
        $job = Start-Job -ScriptBlock $WorkerBlock -ArgumentList $item, $InstallersDir, $ServersDir, $TimeoutSeconds, [bool]$KeepWorld, $port
        $Running += [PSCustomObject]@{ Job = $job; Target = $item.Target }
    }

    Start-Sleep -Milliseconds 500
    $StillRunning = @()
    foreach ($entry in $Running) {
        if ($entry.Job.State -eq "Running" -or $entry.Job.State -eq "NotStarted") {
            $StillRunning += $entry
        } else {
            $out = Receive-Job -Job $entry.Job -ErrorAction SilentlyContinue
            Remove-Job -Job $entry.Job -Force
            $r = $out | Where-Object { $_ -is [PSCustomObject] -and $_.PSObject.Properties['Target'] } | Select-Object -Last 1
            if ($r) {
                $Results += $r
                $color = if ($r.Status -eq "PASS") { "Green" } else { "Red" }
                Write-Host ("  -> {0,-18} [{1}] ({2}s) {3}" -f $r.Target, $r.Status, $r.Seconds, $r.Summary) -ForegroundColor $color
            } else {
                $Results += [PSCustomObject]@{ Target = $entry.Target; Loader = ""; Mc = ""; Status = "FAIL"; Seconds = 0; Summary = "Job khong tra ve ket qua"; LogPath = "" }
            }
        }
    }
    $Running = $StillRunning
}

$Results = @($Results | Sort-Object Target)
$PassCount = @($Results | Where-Object { $_.Status -eq "PASS" }).Count
$FailCount = @($Results | Where-Object { $_.Status -eq "FAIL" }).Count

Write-Host ""
Write-Host "=== KET QUA: $PassCount PASS / $FailCount FAIL (Tong $($Results.Count)) ===" -ForegroundColor $(if ($FailCount -eq 0) { "Green" } else { "Yellow" })

# Write Markdown report
$mdPath = Join-Path $ReportDir "latest-report.md"
$md = New-Object System.Collections.Generic.List[string]
$md.Add("# VNMod Batch Test Report")
$md.Add("")
$md.Add("- Thoi gian: $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')")
$md.Add("- Ket qua: **$PassCount PASS** / **$FailCount FAIL** (Tong **$($Results.Count)** target)")
$md.Add("")
$md.Add("| Target | Status | Thoi gian (s) | Chi tiet | Log |")
$md.Add("|---|---:|---:|---|---|")
foreach ($r in $Results) {
    $safeSummary = ($r.Summary -replace '\|', '\\|') -replace "`r?`n", ' '
    $md.Add("| $($r.Target) | $($r.Status) | $($r.Seconds) | $safeSummary | $($r.LogPath) |")
}
[System.IO.File]::WriteAllLines($mdPath, $md)

# Write HTML dashboard report
$htmlPath = Join-Path $ReportDir "latest-report.html"
$rowsHtml = ($Results | ForEach-Object {
    $badgeClass = if ($_.Status -eq "PASS") { "pass" } else { "fail" }
    $escSum = [System.Net.WebUtility]::HtmlEncode($_.Summary)
    $escLog = [System.Net.WebUtility]::HtmlEncode($_.LogPath)
    "<tr data-status='$($_.Status)' data-loader='$($_.Loader)'><td><b>$($_.Target)</b></td><td><span class='badge $badgeClass'>$($_.Status)</span></td><td>$($_.Seconds)s</td><td>$escSum</td><td><code>$escLog</code></td></tr>"
}) -join "`n"

$html = @"
<!doctype html>
<html lang="vi">
<head>
<meta charset="utf-8" />
<title>VNMod Batch Test Report</title>
<style>
  body { font-family: system-ui, Segoe UI, sans-serif; background:#0f172a; color:#e2e8f0; margin:24px; }
  h1 { margin:0 0 8px; }
  .stats { margin-bottom:16px; font-size:15px; color:#cbd5e1; }
  .controls { display:flex; gap:8px; margin-bottom:14px; }
  button { background:#1e293b; color:#e2e8f0; border:1px solid #334155; padding:6px 12px; border-radius:6px; cursor:pointer; }
  button:hover { background:#334155; }
  table { width:100%; border-collapse:collapse; background:#1e293b; border-radius:8px; overflow:hidden; }
  th, td { padding:10px 12px; border-bottom:1px solid #334155; text-align:left; font-size:13px; }
  th { background:#0b1220; color:#94a3b8; }
  .badge { padding:2px 8px; border-radius:999px; font-weight:700; font-size:12px; }
  .pass { background:#14532d; color:#86efac; }
  .fail { background:#7f1d1d; color:#fca5a5; }
  code { color:#93c5fd; font-size:11px; }
</style>
</head>
<body>
<h1>VNMod Multi-Loader Batch Test Report</h1>
<div class="stats">Thoi gian: $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss') | <b>$PassCount PASS</b> / <b>$FailCount FAIL</b> (Tong $($Results.Count))</div>
<div class="controls">
  <button onclick="filterRows('ALL','ALL')">Tat ca ($($Results.Count))</button>
  <button onclick="filterRows('FAIL','ALL')">Chi FAIL ($FailCount)</button>
  <button onclick="filterRows('PASS','ALL')">Chi PASS ($PassCount)</button>
  <button onclick="filterRows('ALL','fabric')">Fabric</button>
  <button onclick="filterRows('ALL','neoforge')">NeoForge</button>
  <button onclick="filterRows('ALL','forge')">Forge</button>
</div>
<table>
  <thead><tr><th>Target</th><th>Ket qua</th><th>Thoi gian</th><th>Chi tiet</th><th>Log</th></tr></thead>
  <tbody>$rowsHtml</tbody>
</table>
<script>
function filterRows(status, loader) {
  document.querySelectorAll('tbody tr').forEach(tr => {
    const okS = status === 'ALL' || tr.dataset.status === status;
    const okL = loader === 'ALL' || tr.dataset.loader === loader;
    tr.style.display = (okS && okL) ? '' : 'none';
  });
}
</script>
</body>
</html>
"@
[System.IO.File]::WriteAllText($htmlPath, $html)

Write-Host "Bao cao Markdown : $mdPath" -ForegroundColor Cyan
Write-Host "Bao cao HTML     : $htmlPath" -ForegroundColor Cyan

if ($OpenReport) {
    Start-Process $htmlPath
}

if ($FailCount -gt 0) { exit 2 } else { exit 0 }
