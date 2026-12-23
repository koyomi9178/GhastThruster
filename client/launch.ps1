param([Parameter(Mandatory=$true)][ValidatePattern('^validation-[0-9a-f]{32}$')][string]$Profile)
$ErrorActionPreference='Stop'
$base=Split-Path $PSScriptRoot -Parent
. "$base\source\env.ps1"
Set-Location "$base\$Profile"
$jar=(Get-ChildItem mods -Filter GhastThruster*.jar).FullName
$natives=(Get-ChildItem "$v\26.4.1-Fabric 0.20.1-natives" -Recurse -Filter 'lwjgl.dll'|Select-Object -First 1).Directory.FullName
& "$bin\javac.exe" -proc:none -encoding UTF-8 -cp $cp -d launcher "$PSScriptRoot\ClientLauncher.java"
if($LASTEXITCODE){throw 'launcher compile failed'}
& "$bin\javac.exe" -proc:none -encoding UTF-8 -cp "$jar;$cp" -d checks "$PSScriptRoot\ClientCheck.java"
if($LASTEXITCODE){throw 'test compile failed'}
@('version:5141','fullscreen:false','onboardAccessibility:false','narrator:0','renderDistance:4','simulationDistance:5','pauseOnLostFocus:false','soundCategory_master:0.0','maxFps:35','tutorialStep:none','skipMultiplayerWarning:true','showAutosaveIndicator:false','enableVsync:false','particles:2','lang:zh_cn','guiScale:3')|Set-Content -Encoding ascii options.txt
if(Test-Path PASS.txt){Rename-Item -LiteralPath PASS.txt -NewName ("previous-"+[datetime]::UtcNow.Ticks+".txt")}
$log="client-"+[datetime]::UtcNow.Ticks+".log"
$env:SDL_AUDIO_DRIVER="dummy"
& "$bin\java.exe" --enable-native-access=ALL-UNNAMED "-Djava.library.path=$natives" "-Djava.awt.headless=true" "-Dfile.encoding=UTF-8" -XX:ActiveProcessorCount=5 -Xms512M -Xmx2500M -cp "launcher;$cp" ClientLauncher --offlineDeveloperMode --version '26.4.1' --gameDir "$PWD" --assetsDir "$mc\assets" --assetIndex 36 --username ThrusterTest --accessToken '0' --uuid 'fa642ad8a14b3ea18a34f28e00ad9330' --versionType release --width 1080 --height 720 *> $log
$rc=$LASTEXITCODE
Get-Content $log | Select-String 'GT_CHECK|ghast_thruster [0-9]|ERROR|AssertionError|Caused by|Exception in thread|^error|^Exception|^java\.|Failed to|Starting integrated|joined the game' | ForEach-Object { $_.Line.Substring(0,[Math]::Min(340,$_.Line.Length)) } | Select-Object -Last 36
Get-Content $log -Tail 5
if($rc -or !(Test-Path "PASS.txt")){throw "client test failed $rc"}
