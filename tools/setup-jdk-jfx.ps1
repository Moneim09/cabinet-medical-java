$ErrorActionPreference = 'Stop'
$base = Join-Path $env:LOCALAPPDATA 'JavaSetup'
$jdkZip = Join-Path $base 'temurin21.zip'
$jfxZip = Join-Path $base 'openjfx21.zip'
New-Item -ItemType Directory -Force -Path $base | Out-Null
$jdkUrl = 'https://github.com/adoptium/temurin21-binaries/releases/download/jdk-21.0.11+10/OpenJDK21U-jdk_x64_windows_hotspot_21.0.11_10.zip'
$jfxUrl = 'https://download2.gluonhq.com/openjfx/21.0.2/openjfx-21.0.2_windows-x64_bin-sdk.zip'
Write-Host 'Downloading JDK zip...'
Invoke-WebRequest -Uri $jdkUrl -OutFile $jdkZip -UseBasicParsing
Write-Host 'Downloading JavaFX SDK...'
Invoke-WebRequest -Uri $jfxUrl -OutFile $jfxZip -UseBasicParsing
Write-Host 'Extracting JDK...'
Expand-Archive -Path $jdkZip -DestinationPath $base -Force
Write-Host 'Extracting JavaFX...'
Expand-Archive -Path $jfxZip -DestinationPath $base -Force
$jdkRoot = (Get-ChildItem $base -Directory | Where-Object { $_.Name -like 'jdk-*' } | Select-Object -First 1).FullName
if (-not (Test-Path (Join-Path $jdkRoot 'bin\java.exe'))) { throw "JDK extract failed: $jdkRoot" }
Write-Host "JDK_ROOT=$jdkRoot"
