# Builds Ad Astra Space Suit Sealing for one Minecraft version. Run from the Quicreate folder:
#   powershell -ExecutionPolicy Bypass -File .\build-sealing.ps1 -Mc 1.20.1
# 1. Unpacks sealing-<Mc>.zip (from Claude) into Forge Modding\AdAstraSpaceSuitSealing (1.20.1) or
#    Forge Modding\AdAstraSpaceSuitSealing-<Mc> (other versions), deleting the files listed in its _delete.txt.
# 2. Copies the compile-only mod jars from Forge Modding\AdAstraSealingLibs\<Mc>-<loader> into libs\<loader>.
# 3. Builds with the right JDK (17 up to 1.20.1, 21 for 1.20.4 and 1.21.1).
# 4. Copies the finished jars to Forge Modding\AdAstraSealingBuilds\<Mc>, and for 1.20.1 installs the Forge jar
#    into the test pack.
# The Gradle output goes to sealing-build-log-<Mc>.txt here, so Claude can read it if the build fails.

param(
    [string]$Mc = "1.20.1",
    [string]$Instance = "C:\Users\Owner\AppData\Roaming\PrismLauncher\instances\Quicreate Skyblock RFA  0.9.0\minecraft"
)

$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot
$modding = Split-Path $PSScriptRoot -Parent
$zip = Join-Path $PSScriptRoot "sealing-$Mc.zip"
$dest = if ($Mc -eq "1.20.1") { Join-Path $modding 'AdAstraSpaceSuitSealing' } else { Join-Path $modding "AdAstraSpaceSuitSealing-$Mc" }
$libsRoot = Join-Path $modding 'AdAstraSealingLibs'
$out = Join-Path (Join-Path $modding 'AdAstraSealingBuilds') $Mc
$log = Join-Path $PSScriptRoot "sealing-build-log-$Mc.txt"

if (Test-Path $zip) {
    Write-Host "1/5 Unpacking into $dest ..." -ForegroundColor Cyan
    New-Item -ItemType Directory -Force -Path $dest | Out-Null
    Add-Type -AssemblyName System.IO.Compression.FileSystem
    $zf = [System.IO.Compression.ZipFile]::OpenRead($zip)
    $del = $zf.Entries | Where-Object { $_.FullName -eq '_delete.txt' } | Select-Object -First 1
    if ($del) {
        $reader = New-Object System.IO.StreamReader($del.Open())
        $lines = $reader.ReadToEnd() -split "`r?`n" | Where-Object { $_.Trim() -ne '' }
        $reader.Close()
        foreach ($l in $lines) {
            $p = Join-Path $dest ($l.Trim() -replace '/', '\')
            if (Test-Path $p) { Remove-Item -Recurse -Force $p }
        }
    }
    $zf.Dispose()
    Expand-Archive -Path $zip -DestinationPath $dest -Force
    $d = Join-Path $dest '_delete.txt'
    if (Test-Path $d) { Remove-Item -Force $d }
} elseif (-not (Test-Path (Join-Path $dest 'build.gradle'))) {
    throw "sealing-$Mc.zip not found and $dest has no project"
}

Write-Host "2/5 Copying the compile-only mod jars into libs..." -ForegroundColor Cyan
# The 1.20.1 Forge jars are the ones already used by Quicreate.
$forge1201 = Join-Path $libsRoot '1.20.1-forge'
if ($Mc -eq "1.20.1" -and -not (Test-Path $forge1201)) {
    New-Item -ItemType Directory -Force -Path $forge1201 | Out-Null
    foreach ($pattern in 'ad_astra-forge-1.20.1-*.jar', 'botarium-forge-1.20.1-*.jar', 'resourcefullib-forge-1.20.1-*.jar') {
        Get-ChildItem (Join-Path $PSScriptRoot 'libs') -Filter $pattern | Copy-Item -Destination $forge1201
    }
}
$libDirs = Get-ChildItem $libsRoot -Directory | Where-Object { $_.Name -like "$Mc-*" }
if (-not $libDirs) { throw "No folders named $Mc-<loader> in $libsRoot" }
foreach ($dir in $libDirs) {
    $loader = $dir.Name.Substring($Mc.Length + 1)
    $target = Join-Path (Join-Path $dest 'libs') $loader
    if (Test-Path $target) { Remove-Item -Recurse -Force $target }
    New-Item -ItemType Directory -Force -Path $target | Out-Null
    Get-ChildItem $dir.FullName -Filter *.jar -Recurse | ForEach-Object { Copy-Item $_.FullName (Join-Path $target $_.Name.Trim()) }
}

$javaMajor = if ($Mc -in @('1.20.4', '1.20.5', '1.20.6', '1.21', '1.21.1')) { 21 } elseif ($Mc -like '26*') { 25 } else { 17 }
$jdk = Get-ChildItem "C:\Program Files\Eclipse Adoptium", "C:\Program Files\Java" -Directory -ErrorAction SilentlyContinue |
    Where-Object { $_.Name -match "^jdk-$javaMajor(\.|$)" -and (Test-Path "$($_.FullName)\bin\javac.exe") } |
    Select-Object -First 1
if (-not $jdk) { throw "No Java $javaMajor JDK found. Install one with:  winget install EclipseAdoptium.Temurin.$javaMajor.JDK" }
$env:JAVA_HOME = $jdk.FullName
Write-Host "Java: $env:JAVA_HOME"

Write-Host "3/5 Building $Mc (a first build downloads Minecraft and the loaders and takes several minutes)..." -ForegroundColor Cyan
Push-Location $dest
cmd /c "gradlew.bat build --console=plain > `"$log`" 2>&1"
$code = $LASTEXITCODE
Pop-Location
if ($code -ne 0) {
    Write-Host ""
    Write-Host "BUILD FAILED. The errors:" -ForegroundColor Red
    Select-String -Path $log -Pattern 'error:|FAILURE|What went wrong' -Context 0,3 | Select-Object -First 15 | ForEach-Object { $_.ToString() }
    Write-Host "The full output is in sealing-build-log-$Mc.txt. Nothing was installed." -ForegroundColor Red
    exit 1
}

Write-Host "4/5 Collecting the jars into $out ..." -ForegroundColor Cyan
if (Test-Path $out) { Remove-Item -Recurse -Force $out }
New-Item -ItemType Directory -Force -Path $out | Out-Null
$jars = Get-ChildItem $dest -Recurse -Filter 'adastra_sealing-*.jar' |
    Where-Object { $_.FullName -match '\\(forge|fabric|neoforge)\\build\\libs\\' -and $_.Name -notmatch '-(dev|sources|dev-shadow)\.jar$' }
if (-not $jars) { throw "No jars were built. Send sealing-build-log-$Mc.txt to Claude." }
$jars | ForEach-Object { Copy-Item $_.FullName $out; Write-Host "  $($_.Name)" }

if ($Mc -eq "1.20.1") {
    Write-Host "5/5 Installing the Forge jar into the test pack..." -ForegroundColor Cyan
    $mods = Join-Path $Instance "mods"
    $forgeJar = $jars | Where-Object { $_.Name -like 'adastra_sealing-forge-*' } | Select-Object -First 1
    Get-ChildItem $mods -Filter "adastra_sealing-*.jar" | Remove-Item
    Copy-Item $forgeJar.FullName $mods
    Write-Host "Installed $($forgeJar.Name) into the pack." -ForegroundColor Green
} else {
    Write-Host "5/5 Done (no test pack for $Mc)." -ForegroundColor Green
}
if (Test-Path $zip) { Remove-Item -Force $zip }
