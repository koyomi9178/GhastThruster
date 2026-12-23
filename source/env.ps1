$ErrorActionPreference='Stop'
$mc="$env:APPDATA\.minecraft"
$v="$mc\versions\26.4.1-Fabric 0.20.1"
$bin="$mc\runtime\java-runtime-epsilon\bin"
$cp=@("$v\26.4.1-Fabric 0.20.1.jar")
foreach($lib in (Get-Content "$v\26.4.1-Fabric 0.20.1.json" -Raw|ConvertFrom-Json).libraries){
 $a=$lib.name.Split(':')
 if($a.Length -eq 3){
 $path="$mc\libraries\"+$a[0].Replace('.','\')+"\$($a[1])\$($a[2])\$($a[1])-$($a[2]).jar"
 if(Test-Path $path){$cp+=$path}
 }
}
$cp=$cp -join ';'
