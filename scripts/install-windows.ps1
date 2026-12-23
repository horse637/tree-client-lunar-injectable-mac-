# installs the loader + newest tree jar into ~\.weave and adds weave to lunar's jvm args, then opens lunar
$ErrorActionPreference = 'Stop'
$here = Split-Path -Parent $MyInvocation.MyCommand.Path
$weave = Join-Path $env:USERPROFILE '.weave'
$mods = Join-Path $weave 'mods\1.8.9'
$agent = Join-Path $weave 'weave-loader.jar'
$settings = Join-Path $env:USERPROFILE '.lunarclient\settings\launcher.json'

New-Item -ItemType Directory -Force -Path $mods | Out-Null
$loader = Get-ChildItem -Path $here -Filter 'weave-loader-*.jar' | Sort-Object Name -Descending | Select-Object -First 1
$tree = Get-ChildItem -Path $here -Filter 'tree-lunar-*.jar' | Where-Object { $_.Name -match '^tree-lunar-(\d+\.\d+\.\d+)\.jar$' } |
    Sort-Object { [version]($_.BaseName -replace 'tree-lunar-', '') } -Descending | Select-Object -First 1
if (-not $loader -or -not $tree) { throw 'Put weave-loader-*.jar and a tree-lunar-*.jar next to this script.' }
Copy-Item -Force $loader.FullName $agent
Get-ChildItem -Path $weave, $mods -Filter 'tree-lunar-*.jar' -ErrorAction SilentlyContinue | Remove-Item -Force
Copy-Item -Force $tree.FullName $mods

# lunar has to be closed or it writes its settings back over ours
Get-Process -Name 'Lunar Client' -ErrorAction SilentlyContinue | Stop-Process -Force
Start-Sleep -Seconds 2

if (-not (Test-Path $settings)) { throw "Open Lunar once first, $settings doesn't exist yet." }
if (-not (Test-Path "$settings.tree-backup")) { Copy-Item $settings "$settings.tree-backup" }
$json = Get-Content -Raw -Encoding UTF8 $settings | ConvertFrom-Json
if (-not $json.settings) { $json | Add-Member -NotePropertyName settings -NotePropertyValue ([pscustomobject]@{}) }
$agentArg = '-javaagent:' + ($agent -replace '\\', '/')
$jvm = ''
if ($json.settings.PSObject.Properties['jvmArgs']) { $jvm = [string]$json.settings.jvmArgs }
$jvm = $jvm.Trim()
if ($jvm -notlike "*$agentArg*") { $jvm = ($jvm + ' ' + $agentArg).Trim() }
if ($json.settings.PSObject.Properties['jvmArgs']) { $json.settings.jvmArgs = $jvm } else { $json.settings | Add-Member -NotePropertyName jvmArgs -NotePropertyValue $jvm }
$out = $json | ConvertTo-Json -Depth 100
[System.IO.File]::WriteAllText($settings, $out, (New-Object System.Text.UTF8Encoding $false))
Write-Host "JVM args: $jvm"

$exe = @(
    (Join-Path $env:LOCALAPPDATA 'Programs\lunarclient\Lunar Client.exe'),
    (Join-Path $env:ProgramFiles 'Lunar Client\Lunar Client.exe')
) | Where-Object { Test-Path $_ } | Select-Object -First 1
if ($exe) { Start-Process $exe } else { Write-Host 'Open Lunar Client yourself.' }
if ($agent -match ' ') { Write-Host 'Warning: your user folder has a space in it, Lunar may not pass the agent path right.' }
Write-Host 'Done. Launch 1.8.9 from the launcher, Tree loads with it.'
