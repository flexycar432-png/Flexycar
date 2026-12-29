# Play Verse — Real Windows 10/11 Host Telemetry & Safe Installer Agent
# Run this script on your REAL licensed Windows 10/11 PC or cloud GPU VM.
# Set environment variables BEFORE running:
#   $env:CLOUDPC_BACKEND_URL = "https://cloudpc.yourdomain.com"
#   $env:CLOUDPC_INSTANCE_ID = "home-win11-rtx"
#   $env:AGENT_API_TOKEN     = "<matches AGENT_API_TOKEN on backend>"

param(
    [int]$IntervalSeconds = 20
)

$ErrorActionPreference = "SilentlyContinue"
$backendUrl = ($env:CLOUDPC_BACKEND_URL).TrimEnd("/")
$instanceId = $env:CLOUDPC_INSTANCE_ID
$agentToken = $env:AGENT_API_TOKEN

if (-not $backendUrl -or -not $instanceId -or -not $agentToken) {
    Write-Host "ERROR: Set CLOUDPC_BACKEND_URL, CLOUDPC_INSTANCE_ID, and AGENT_API_TOKEN environment variables first." -ForegroundColor Red
    exit 1
}

function Get-RealInstalledApps {
    $found = @()
    $checks = @{
        "chrome"          = @("C:\Program Files\Google\Chrome\Application\chrome.exe")
        "edge"            = @("C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe")
        "vscode"          = @("$env:LOCALAPPDATA\Programs\Microsoft VS Code\Code.exe", "C:\Program Files\Microsoft VS Code\Code.exe")
        "visual_studio"   = @("C:\Program Files\Microsoft Visual Studio\2022\Community\Common7\IDE\devenv.exe")
        "steam"           = @("C:\Program Files (x86)\Steam\steam.exe")
        "vlc"             = @("C:\Program Files\VideoLAN\VLC\vlc.exe")
        "git"             = @("C:\Program Files\Git\bin\git.exe")
        "nodejs"          = @("C:\Program Files\nodejs\node.exe")
        "davinci_resolve" = @("C:\Program Files\Blackmagic Design\DaVinci Resolve\Resolve.exe")
        "gimp"            = @("C:\Program Files\GIMP 2\bin\gimp-2.10.exe")
        "audacity"        = @("C:\Program Files\Audacity\audacity.exe")
        "office"          = @("C:\Program Files\Microsoft Office\root\Office16\WINWORD.EXE")
        "photoshop"       = @("C:\Program Files\Adobe\Adobe Photoshop 2025\Photoshop.exe", "C:\Program Files\Adobe\Adobe Photoshop 2024\Photoshop.exe")
    }
    foreach ($key in $checks.Keys) {
        foreach ($p in $checks[$key]) {
            if (Test-Path $p) {
                $found += $key
                break
            }
        }
    }
    return $found
}

Write-Host "Play Verse Windows Host Agent started for instance '$instanceId' -> $backendUrl" -ForegroundColor Cyan

while ($true) {
    $cpuLoad = (Get-CimInstance Win32_Processor | Measure-Object -Property LoadPercentage -Average).Average
    $cpuCores = (Get-CimInstance Win32_Processor | Measure-Object -Property NumberOfLogicalProcessors -Sum).Sum
    $os = Get-CimInstance Win32_OperatingSystem
    $ramTotalGb = [math]::Round($os.TotalVisibleMemorySize / 1MB, 0)
    $ramFreeGb  = [math]::Round($os.FreePhysicalMemory / 1MB, 1)
    $ramUsedGb  = [math]::Round(($os.TotalVisibleMemorySize - $os.FreePhysicalMemory) / 1MB, 1)

    $drive = Get-PSDrive -Name C -ErrorAction SilentlyContinue
    $ssdTotalGb = if ($drive) { [math]::Round(($drive.Used + $drive.Free) / 1GB, 0) } else { $null }
    $ssdUsedGb  = if ($drive) { [math]::Round($drive.Used / 1GB, 1) } else { $null }

    $gpuModel = (Get-CimInstance Win32_VideoController | Select-Object -First 1).Name
    $gpuVramGb = $null
    if (Get-Command nvidia-smi -ErrorAction SilentlyContinue) {
        $nvsmi = nvidia-smi --query-gpu=name,memory.total --format=csv,noheader,nounits 2>$null | Select-Object -First 1
        if ($nvsmi) {
            $parts = $nvsmi -split ","
            if ($parts.Length -ge 2) {
                $gpuModel = $parts[0].Trim()
                $gpuVramGb = [math]::Round(([double]$parts[1].Trim()) / 1024, 0)
            }
        }
    }

    $payload = @{
        instanceId    = $instanceId
        installedApps = @(Get-RealInstalledApps)
        hardware      = @{
            cpuCores        = [int]$cpuCores
            cpuUsagePercent = [double]$cpuLoad
            ramTotalGb      = [int]$ramTotalGb
            ramUsedGb       = [double]$ramUsedGb
            gpuModel        = "$gpuModel"
            gpuVramGb       = $gpuVramGb
            storageTotalGb  = $ssdTotalGb
            storageUsedGb   = $ssdUsedGb
        }
    } | ConvertTo-Json -Depth 5

    try {
        $resp = Invoke-RestMethod -Method Post `
            -Uri "$backendUrl/api/cloudpc/agent/heartbeat" `
            -Headers @{ Authorization = "Bearer $agentToken" } `
            -ContentType "application/json" `
            -Body $payload `
            -TimeoutSec 10

        if ($resp.installTasks) {
            foreach ($task in $resp.installTasks) {
                $wingetId = "$($task.wingetId)"
                if ($wingetId -match '^[A-Za-z0-9._-]+$') {
                    Write-Host "Installing allow-listed package: $wingetId" -ForegroundColor Yellow
                    Start-Process -FilePath "winget" -ArgumentList "install --id $wingetId -e --silent --accept-package-agreements --accept-source-agreements" -NoNewWindow -Wait
                }
            }
        }
    } catch {
        Write-Host "Heartbeat failed: $($_.Exception.Message)" -ForegroundColor DarkYellow
    }

    Start-Sleep -Seconds $IntervalSeconds
}
