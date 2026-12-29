param(
  [string]$Output = "SIRH_PFA_livraison.zip"
)

$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$outPath = Join-Path $root $Output
if (Test-Path $outPath) { Remove-Item $outPath -Force }

$excludeDirs = @('node_modules', 'venv', 'target', 'dist', '.angular', '__pycache__', '.pytest_cache', 'data\\chroma_db', 'uploads', '.git', '.idea')
$excludeFiles = @('.env', '*.log', '*.pyc')

$temp = Join-Path $env:TEMP ("sirh_delivery_" + [guid]::NewGuid().ToString("N"))
New-Item -ItemType Directory -Path $temp | Out-Null

Get-ChildItem -LiteralPath $root -Force | ForEach-Object {
  if ($_.Name -in @('.env', 'package-delivery.ps1', $Output)) { return }
  $dest = Join-Path $temp $_.Name
  if ($_.PSIsContainer) {
    robocopy $_.FullName $dest /E /XD $excludeDirs /XF $excludeFiles /NFL /NDL /NJH /NJS /NC /NS | Out-Null
  } else {
    Copy-Item $_.FullName $dest -Force
  }
}

Compress-Archive -Path (Join-Path $temp '*') -DestinationPath $outPath -Force
Remove-Item $temp -Recurse -Force
Write-Output "Archive creee: $outPath"
