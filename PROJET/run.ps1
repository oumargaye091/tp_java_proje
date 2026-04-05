$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$outDir = Join-Path $projectRoot "out"
$jarPath = Join-Path $projectRoot "lib\sqlite-jdbc.jar"
$dataDir = Join-Path $projectRoot "data"
$sourceFiles = Get-ChildItem -Path (Join-Path $projectRoot "src") -Recurse -Filter *.java | ForEach-Object { $_.FullName }

if (-not (Test-Path $jarPath)) {
    throw "Driver SQLite introuvable: $jarPath"
}

New-Item -ItemType Directory -Force -Path $dataDir | Out-Null

if (Test-Path $outDir) {
    Remove-Item -Recurse -Force $outDir -ErrorAction SilentlyContinue
}

New-Item -ItemType Directory -Force -Path $outDir | Out-Null

javac -cp $jarPath -d $outDir $sourceFiles
if ($LASTEXITCODE -ne 0) {
    throw "La compilation a echoue."
}

java --enable-native-access=ALL-UNNAMED -cp "$outDir;$jarPath" main.Main
if ($LASTEXITCODE -ne 0) {
    throw "L'execution a echoue."
}
