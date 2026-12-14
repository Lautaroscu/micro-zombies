Set-Location $PSScriptRoot
if (Test-Path out) { Remove-Item -Recurse -Force out }
New-Item -ItemType Directory -Path out | Out-Null
javac -d out (Get-ChildItem -Recurse -Filter *.java src).FullName
java -cp out com.microzombies.Main
