$ErrorActionPreference='Stop'
Set-Location $PSScriptRoot
. ../../../env.ps1
$jar=(Get-ChildItem mods -Filter GhastThruster*.jar).FullName
$api=(Get-ChildItem "$v/mods" -Filter 'fabric-api-0.170.0+26.4.1.jar').FullName
if(!(Test-Path "mods/fabric-api-0.170.0+26.4.1.jar")){Copy-Item $api mods/}
& "$bin\javac.exe" -proc:none -cp $cp -d launcher LoaderSmoke.java
if($LASTEXITCODE){throw 'launch compile failed'}
& "$bin\javac.exe" -proc:none -cp "$jar;$cp" -d checks RenderCheck.java
if($LASTEXITCODE){throw 'check compile failed'}
$natives=(Get-ChildItem "$v/26.4.1-Fabric 0.20.1-natives/" -Recurse -Filter 'lwjgl.dll'|Select-Object -First 1).Directory.FullName
& "$bin\java.exe" --enable-native-access=ALL-UNNAMED "-Djava.library.path=$natives" "-Djava.awt.headless=true" -cp "launcher;$cp" LoaderSmoke *> result.log
Get-Content result.log |Select-String 'ghast_thruster|PASS|injected methods|Exception|ERROR|Caused by|Error:'|Select-Object -First 22
Get-Content result.log -Tail 8

