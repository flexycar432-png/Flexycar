<#
.SYNOPSIS
  Hardens RDP on an authorized, persistent Windows 10/11 VM for private Tailscale-only access.
  - Enforces Network Level Authentication (NLA).
  - Restricts TCP/UDP 3389 strictly to Tailscale CGNAT subnet (100.64.0.0/10).
  - Never hardcodes passwords or downloads unverified batch scripts.
  - Reports installed development tools safely to the Play Verse gateway if WIN11_AGENT_TOKEN is set.
#>

$ErrorActionPreference = 'Stop'

# 1. Verify Administrator privileges
$isAdmin = ([Security.Principal.WindowsPrincipal][Security.Principal.WindowsIdentity]::GetCurrent()).IsInRole(
    [Security.Principal.WindowsBuiltInRole]::Administrator
)
if (-not $isAdmin) {
    throw "Run this script from an elevated (Administrator) PowerShell prompt."
}

# 2. Enforce RDP enabled with Network Level Authentication (NLA) & TLS
Set-ItemProperty -Path 'HKLM:\System\CurrentControlSet\Control\Terminal Server' -Name 'fDenyTSConnections' -Value 0
Set-ItemProperty -Path 'HKLM:\System\CurrentControlSet\Control\Terminal Server\WinStations\RDP-Tcp' -Name 'UserAuthentication' -Value 1
Set-ItemProperty -Path 'HKLM:\System\CurrentControlSet\Control\Terminal Server\WinStations\RDP-Tcp' -Name 'SecurityLayer' -Value 2

# 3. Disable broad built-in Remote Desktop firewall rules so RDP is NOT exposed publicly
Get-NetFirewallRule -DisplayGroup 'Remote Desktop' -ErrorAction SilentlyContinue | Disable-NetFirewallRule

# 4. Allow TCP 3389 STRICTLY from Tailscale CGNAT range (100.64.0.0/10)
$ruleName = 'PlayVerse-RDP-Tailscale-Only'
if (Get-NetFirewallRule -DisplayName $ruleName -ErrorAction SilentlyContinue) {
    Remove-NetFirewallRule -DisplayName $ruleName
}
New-NetFirewallRule -DisplayName $ruleName `
    -Direction Inbound `
    -Protocol TCP `
    -LocalPort 3389 `
    -RemoteAddress '100.64.0.0/10' `
    -Profile Any `
    -Action Allow | Out-Null

# 5. Check Tailscale connectivity (must be installed from https://tailscale.com/download/windows)
$tsPath = (Get-Command tailscale -ErrorAction SilentlyContinue)?.Source
$tsIp = if ($tsPath) { (& $tsPath ip -4 2>$null | Select-Object -First 1) } else { $null }

# 6. Check installed dev tools
$tools = @{
    python = [bool](Get-Command python -ErrorAction SilentlyContinue)
    vscode = [bool](Get-Command code -ErrorAction SilentlyContinue)
    node   = [bool](Get-Command node -ErrorAction SilentlyContinue)
    git    = [bool](Get-Command git -ErrorAction SilentlyContinue)
    ffmpeg = [bool](Get-Command ffmpeg -ErrorAction SilentlyContinue)
}

Write-Host "NLA enforced: YES (UserAuthentication=1, SecurityLayer=2)"
Write-Host "Public RDP firewall rules: DISABLED"
Write-Host "Tailscale-only rule ($ruleName): 100.64.0.0/10 -> TCP 3389"
Write-Host "Tailscale IPv4: $(if ($tsIp) { $tsIp } else { 'Not joined yet - run tailscale up' })"
Write-Host "Detected Tools: $($tools | ConvertTo-Json -Compress)"

# 7. Optional telemetry push to Play Verse gateway (credentials come ONLY from environment variables)
if ($env:WIN11_GATEWAY_URL -and $env:WIN11_AGENT_TOKEN) {
    $os = Get-CimInstance Win32_OperatingSystem
    $disk = Get-CimInstance Win32_LogicalDisk -Filter "DeviceID='C:'"
    $payload = @{
        osName      = $os.Caption
        cpuCores    = [Environment]::ProcessorCount
        ramTotalGb  = [math]::Round($os.TotalVisibleMemorySize / 1MB, 1)
        diskFreeGb  = [math]::Round($disk.FreeSpace / 1GB, 1)
        nlaEnabled  = $true
        tailscaleIp = $tsIp
        tools       = $tools
    } | ConvertTo-Json -Depth 4

    Invoke-RestMethod -Uri "$($env:WIN11_GATEWAY_URL.TrimEnd('/'))/api/win11/agent/telemetry" `
        -Method Post `
        -Headers @{ Authorization = "Bearer $($env:WIN11_AGENT_TOKEN)" } `
        -ContentType 'application/json' `
        -Body $payload | Out-Null
    Write-Host "Telemetry reported to gateway."
}
