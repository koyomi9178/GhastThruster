$ErrorActionPreference='Stop'
$root=Split-Path $PSScriptRoot -Parent
. "$root\source\env.ps1"
$version=(Get-Content -Raw -Encoding utf8 "$root\source\turbine\resources\fabric.mod.json" | ConvertFrom-Json).version
$jar=Get-Item -LiteralPath "$root\source\GhastThruster-$version-fabric-26.4.1.jar"
$api=Get-Item -LiteralPath "$v\mods\fabric-api-0.170.0+26.4.1.jar"
$profile='validation-'+[guid]::NewGuid().ToString('N')
$dir=Join-Path $root $profile
New-Item -ItemType Directory -Path "$dir\mods" | Out-Null
Copy-Item -LiteralPath $jar.FullName,$api.FullName -Destination "$dir\mods"
Push-Location
try{
  & "$PSScriptRoot\launch.ps1" $profile
  & "$PSScriptRoot\launch.ps1" $profile
  if(!(Select-String -Path "$dir\client-*.log" -SimpleMatch "PASS client auto-fill from recipe book" -Quiet)){throw 'Recipe book test failed'}
  Write-Output "Client validation passed. Logs and screenshots in $dir"
} finally {Pop-Location}
