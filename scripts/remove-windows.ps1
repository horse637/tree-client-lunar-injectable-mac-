# takes tree and the loader back out, everything else in lunar's settings stays
$ErrorActionPreference = 'Stop'
trap { Write-Host "`nSomething went wrong: $_" -ForegroundColor Red; exit 1 }
$weave = Join-Path $env:USERPROFILE '.weave'
$agent = Join-Path $weave 'weave-loader.jar'
if ($agent -match ' ') { $agent = Join-Path $env:PUBLIC 'weave\weave-loader.jar' }
$settings = Join-Path $env:USERPROFILE '.lunarclient\settings\launcher.json'

Get-Process -Name 'Lunar Client' -ErrorAction SilentlyContinue | Stop-Process -Force
Start-Sleep -Seconds 2

$modsRoot = Join-Path $weave 'mods'
Get-ChildItem -Path $modsRoot -Recurse -Filter 'tree-lunar-*.jar' -ErrorAction SilentlyContinue | Remove-Item -Force

# other weave mods still need the loader
if (Get-ChildItem -Path $modsRoot -Recurse -Filter '*.jar' -ErrorAction SilentlyContinue) {
    Write-Host 'Tree is removed. The Weave loader stays because you have other Weave mods.'
    exit 0
}

if (Test-Path $settings) {
    $json = Get-Content -Raw -Encoding UTF8 $settings | ConvertFrom-Json
    if ($json.settings -and $json.settings.PSObject.Properties['jvmArgs']) {
        $jvm = ([string]$json.settings.jvmArgs).Replace('-javaagent:' + ($agent -replace '\\', '/'), '')
        $json.settings.jvmArgs = ($jvm -replace ' {2,}', ' ').Trim()
        [System.IO.File]::WriteAllText($settings, ($json | ConvertTo-Json -Depth 100), (New-Object System.Text.UTF8Encoding $false))
        Write-Host "JVM args: $($json.settings.jvmArgs)"
    }
}
if (Test-Path $agent) { Remove-Item -Force $agent }
Write-Host 'Tree is removed. Lunar works like before.'
