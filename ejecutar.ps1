# Compila y abre la interfaz. Uso:  powershell -File ejecutar.ps1   (agrega --vacio para arrancar sin datos de ejemplo)
$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
New-Item -ItemType Directory -Force out | Out-Null
javac -encoding UTF-8 -d out (Get-ChildItem src -Recurse -Filter *.java).FullName
java -cp out ui.Main @args
