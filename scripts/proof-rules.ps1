$ErrorActionPreference = "Continue"
$root = Split-Path -Parent $PSScriptRoot
Set-Location $root

Write-Host "=== Lines > 100 ==="
$long = @()
Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object {
  $n = 0
  foreach ($line in Get-Content $_.FullName) {
    $n++
    if ($line.Length -gt 100) {
      $long += ("{0}:{1}" -f $_.FullName, $n)
    }
  }
}
if ($long.Count -eq 0) { Write-Host "(none)" } else { $long }

Write-Host "=== Tabs ==="
$tabs = Select-String -Path (Get-ChildItem src -Recurse -Filter *.java).FullName -Pattern "`t" -SimpleMatch
if (-not $tabs) { Write-Host "(none)" } else { $tabs }

Write-Host "=== Empty catch ==="
$empty = Select-String -Path (Get-ChildItem src -Recurse -Filter *.java).FullName -Pattern "catch\s*\([^)]*\)\s*\{\s*\}"
if (-not $empty) { Write-Host "(none)" } else { $empty }

Write-Host "=== Model imports service/cli ==="
$modelBad = Select-String -Path (Get-ChildItem src\main\java\org\example\model -Recurse -Filter *.java).FullName -Pattern "import org\.example\.(service|cli)"
if (-not $modelBad) { Write-Host "(none)" } else { $modelBad }

Write-Host "=== Service imports cli ==="
$svcBad = Select-String -Path (Get-ChildItem src\main\java\org\example\service -Recurse -Filter *.java).FullName -Pattern "import org\.example\.cli"
if (-not $svcBad) { Write-Host "(none)" } else { $svcBad }

Write-Host "=== Boolean flag params in non-private methods ==="
# heuristic: method signatures with boolean param
$flags = Select-String -Path (Get-ChildItem src\main -Recurse -Filter *.java).FullName -Pattern "public .*\(.*\bboolean\b.*=|public .*\(.*\bboolean\b [^)]*\)"
# exclude equals and record components / isX names in params carefully
$flags = $flags | Where-Object { $_.Line -notmatch "equals\(" -and $_.Line -notmatch "record " }
if (-not $flags) { Write-Host "(none)" } else { $flags }

Write-Host "=== return null in non-private methods (approx) ==="
$nulls = Select-String -Path (Get-ChildItem src\main -Recurse -Filter *.java).FullName -Pattern "return null;"
# show with context of previous non-empty line visibility - filter private methods by simple heuristic
if (-not $nulls) { Write-Host "(none)" } else { $nulls }

Write-Host "=== DONE ==="
