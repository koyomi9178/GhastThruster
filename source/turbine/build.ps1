$ErrorActionPreference='Stop'
Set-Location $PSScriptRoot
. ../env.ps1
node mesh.cjs
if($LASTEXITCODE){throw "Failed to build model"}
& "$bin\javac.exe" -encoding UTF-8 -proc:none -cp $cp -d classes (Get-ChildItem -Recurse src -Filter *.java).FullName
if($LASTEXITCODE){throw "Compile failed"}
& "$bin\javac.exe" -encoding UTF-8 -proc:none -cp "classes;$cp" -d test testsrc/jet/Test.java
if($LASTEXITCODE){throw "Test compile failed"}
& "$bin\java.exe" -cp "classes;resources;test;$cp" jet.Test
if($LASTEXITCODE){throw "Tests failed"}
$version=(Get-Content -Raw -Encoding utf8 resources/fabric.mod.json | ConvertFrom-Json).version
$jar="GhastThruster-$version-fabric-26.4.1.jar"
& "$bin\jar.exe" cf "../$jar" -C classes . -C resources .
if($LASTEXITCODE){throw "Pack failed"}
New-Item -ItemType Directory -Force artwork/smoke/mods | Out-Null
Copy-Item "../$jar" artwork/smoke/mods/GhastThruster-local.jar -Force

