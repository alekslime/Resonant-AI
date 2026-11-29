# Resonant pre-demo check. Run from anywhere:
#   powershell -ExecutionPolicy Bypass -File C:\Users\aleks\Resonant-AI\agent\demo_check.ps1
# Options:
#   -NoStart      run the checks only, do not start the agent
#   -KeepAwake    set "never sleep" while plugged in (may need admin on some PCs)
#   -ExpectedHost resonant1-iqwtu0hn   warn if LIVEKIT_URL points at a different project

param(
    [switch]$NoStart,
    [switch]$KeepAwake,
    [string]$ExpectedHost = "resonant1-iqwtu0hn"
)

$ErrorActionPreference = "Continue"
$agentDir = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $agentDir

$script:fails = 0
$script:warns = 0
function Ok($m)   { Write-Host "[ OK ]  $m" -ForegroundColor Green }
function Warn($m) { Write-Host "[WARN]  $m" -ForegroundColor Yellow; $script:warns++ }
function Fail($m) { Write-Host "[FAIL]  $m" -ForegroundColor Red;    $script:fails++ }

Write-Host "`nResonant demo check  ($agentDir)`n"

# 1. Python
$py = Get-Command python -ErrorAction SilentlyContinue
if ($py) { Ok "python found: $(& python --version 2>&1)" } else { Fail "python not found on PATH" }

# 2. .env present and complete
$envFile = Join-Path $agentDir ".env"
$envVars = @{}
if (Test-Path $envFile) {
    Get-Content $envFile | ForEach-Object {
        if ($_ -match '^\s*([A-Z_][A-Z0-9_]*)\s*=\s*(.*?)\s*$') { $envVars[$Matches[1]] = $Matches[2].Trim('"').Trim("'") }
    }
    foreach ($k in "LIVEKIT_URL", "LIVEKIT_API_KEY", "LIVEKIT_API_SECRET") {
        if ($envVars[$k]) { Ok "$k is set in .env" } else { Fail "$k is missing in .env" }
    }
    if ($envVars["LIVEKIT_URL"]) {
        $hostName = ($envVars["LIVEKIT_URL"] -replace '^wss?://', '') -replace '\..*$', ''
        if ($hostName -eq $ExpectedHost) { Ok "LIVEKIT_URL points at project '$hostName'" }
        else { Warn "LIVEKIT_URL is '$hostName', expected '$ExpectedHost'. Must match the project the phone app uses." }
    }
} else {
    Fail ".env not found in $agentDir"
}

# 3. Old keys in the Windows/PowerShell environment override .env
foreach ($k in "LIVEKIT_URL", "LIVEKIT_API_KEY", "LIVEKIT_API_SECRET", "LIVEKIT_INFERENCE_API_KEY", "LIVEKIT_INFERENCE_API_SECRET") {
    $v = [Environment]::GetEnvironmentVariable($k)
    if ($v) {
        if ($envVars[$k] -and $envVars[$k] -eq $v) { continue }
        Fail "$k is set in the environment and differs from .env. Clear it: Remove-Item Env:$k (and remove it from Windows environment variables)"
    }
}

# 4. Internet reachability
foreach ($h in "agent-gateway.livekit.cloud") {
    $t = Test-NetConnection -ComputerName $h -Port 443 -WarningAction SilentlyContinue
    if ($t.TcpTestSucceeded) { Ok "can reach $h:443" } else { Fail "cannot reach $h:443 (no internet, or the network blocks it)" }
}
if ($envVars["LIVEKIT_URL"]) {
    $lk = $envVars["LIVEKIT_URL"] -replace '^wss?://', '' -replace '/.*$', ''
    $t = Test-NetConnection -ComputerName $lk -Port 443 -WarningAction SilentlyContinue
    if ($t.TcpTestSucceeded) { Ok "can reach $lk:443" } else { Fail "cannot reach $lk:443" }
}

# 5. Inference + clock (uses inference_check.py)
if ($py -and (Test-Path "inference_check.py")) {
    $out = (& python inference_check.py 2>&1) | Out-String
    if ($out -match 'status\s*:\s*200') { Ok "LiveKit Inference answered 200" }
    elseif ($out -match 'status\s*:\s*(\d+)') { Fail "LiveKit Inference status $($Matches[1]). Output:`n$out" }
    else { Fail "inference_check.py gave no status. Output:`n$out" }
    if ($out -match 'clock\s*:\s*this PC is ([+-]?\d+) s') {
        $drift = [math]::Abs([int]$Matches[1])
        if ($drift -le 5) { Ok "clock within $drift s of LiveKit" }
        else { Fail "clock is off by $drift s. Fix: Settings > Time & language > Date & time > Sync now" }
    } else { Warn "could not read the clock offset from inference_check.py" }
} elseif ($py) {
    Warn "inference_check.py not found, skipping the Inference and clock check"
}

# 6. Power: plugged in? sleep?
$bat = Get-CimInstance Win32_Battery -ErrorAction SilentlyContinue
if ($bat) {
    if ($bat.BatteryStatus -eq 1) { Fail "laptop is on battery ($($bat.EstimatedChargeRemaining)%). Plug it in." }
    else { Ok "laptop is plugged in" }
}
if ($KeepAwake) {
    powercfg /change standby-timeout-ac 0 2>$null
    powercfg /change monitor-timeout-ac 0 2>$null
    if ($LASTEXITCODE -eq 0) { Ok "sleep and screen-off disabled while plugged in" } else { Warn "could not change power settings (try an admin PowerShell)" }
} else {
    Warn "sleep not changed (run with -KeepAwake, or set Power & sleep to Never while plugged in)"
}

# 7. Apps that grab the mic or speakers
$noisy = "Teams", "ms-teams", "Discord", "Zoom", "Skype", "Slack", "Spotify", "Webex"
$running = Get-Process -ErrorAction SilentlyContinue | Where-Object { $noisy -contains $_.ProcessName } |
    Select-Object -ExpandProperty ProcessName -Unique
if ($running) { Warn "these may grab audio or show popups: $($running -join ', ')" } else { Ok "no chat or music apps running" }

# 8. Summary
Write-Host ""
if ($script:fails -gt 0) {
    Write-Host "NOT READY: $($script:fails) failure(s), $($script:warns) warning(s). Fix the red items and run again." -ForegroundColor Red
    exit 1
}
Write-Host "READY: all checks passed ($($script:warns) warning(s))." -ForegroundColor Green
if ($NoStart) { exit 0 }

# 9. Start the agent in its own window so you can glance at it
Write-Host "Starting the agent in a new window. Look for 'registered worker' there."
Start-Process powershell -ArgumentList "-NoExit", "-Command", "Set-Location '$agentDir'; python agent_v2.py dev"
Write-Host "Then: open the app on the phone, start a Live chat, and do one English and one Albanian warm-up sentence."
