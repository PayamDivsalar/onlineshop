<#
  Renders every PlantUML source in docs/diagrams/src into docs/diagrams/img (SVG + PNG).

  Requirements: Java 17+ and plantuml.jar (the layout engine "elk" is bundled in the jar,
  Graphviz is NOT needed).
    - set $env:PLANTUML_JAR to the jar path, or
    - put plantuml.jar next to this script, or
    - let the script download it once into docs/tools/.cache (needs internet).

  Usage:   powershell -File docs/tools/render-diagrams.ps1 [-Only cd-01]
#>
param([string]$Only = '')

$ErrorActionPreference = 'Stop'
$docs = Split-Path -Parent $PSScriptRoot
$src  = Join-Path $docs 'diagrams\src'
$img  = Join-Path $docs 'diagrams\img'
$cache = Join-Path $PSScriptRoot '.cache'
New-Item -ItemType Directory -Force $img, $cache | Out-Null

$jar = $env:PLANTUML_JAR
if (-not $jar) {
  foreach ($candidate in @((Join-Path $PSScriptRoot 'plantuml.jar'), (Join-Path $cache 'plantuml.jar'),
                           (Join-Path $env:TEMP 'uml-tools\plantuml.jar'))) {
    if (Test-Path $candidate) { $jar = $candidate; break }
  }
}
if (-not $jar) {
  $jar = Join-Path $cache 'plantuml.jar'
  Write-Host "Downloading plantuml.jar to $jar ..."
  Invoke-WebRequest -Uri 'https://github.com/plantuml/plantuml/releases/latest/download/plantuml.jar' `
    -OutFile $jar -UseBasicParsing
}

$files = Get-ChildItem $src -Filter '*.puml' | Where-Object { $_.Name -notlike '_*' -and $_.Name -like "$Only*" }
if (-not $files) { throw "No diagram sources matched '$Only'." }

# NOTE: Java mangles non-ASCII command-line arguments on Windows (this repo lives in a folder with
# Persian characters), so run from the source folder and pass only relative ASCII paths.
Push-Location $src
try {
  foreach ($format in 'svg', 'png') {
    $names = $files | ForEach-Object { $_.Name }
    & java '-Djava.awt.headless=true' '-DPLANTUML_LIMIT_SIZE=16384' -jar $jar "-t$format" -charset UTF-8 -o '..\img' @names
    if ($LASTEXITCODE -ne 0) { throw "PlantUML failed for format $format (exit $LASTEXITCODE)" }
  }
} finally { Pop-Location }
Write-Host ("Rendered {0} diagram(s) into {1}" -f $files.Count, $img)
