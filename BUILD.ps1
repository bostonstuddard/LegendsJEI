$ErrorActionPreference = "Stop"
$GradleVersion = "9.5.1"
$ProjectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path

$CacheBase = if ($env:LOCALAPPDATA) {
    Join-Path $env:LOCALAPPDATA "LegendsRPG-JEI"
} else {
    Join-Path $env:USERPROFILE ".legendsrpg-jei"
}
$GradleRoot = Join-Path $CacheBase "gradle"
$GradleHome = Join-Path $GradleRoot "gradle-$GradleVersion"
$GradleExe = Join-Path $GradleHome "bin\gradle.bat"
$NestedJarDirectory = Join-Path $ProjectRoot "src\main\resources\META-INF\jars"

Add-Type -AssemblyName System.IO.Compression.FileSystem

function Stop-LegendsGradleProcesses {
    param([int]$WaitMilliseconds = 1200)

    if (Test-Path $GradleExe) {
        try {
            & $GradleExe --stop | Out-Null
        } catch {
            Write-Warning "Gradle --stop did not complete cleanly."
        }
    }

    try {
        Get-CimInstance Win32_Process -Filter "Name = 'java.exe' OR Name = 'javaw.exe'" |
            Where-Object { $_.CommandLine -match 'org\.gradle\.launcher\.daemon\.bootstrap\.GradleDaemon' } |
            ForEach-Object {
                Stop-Process -Id $_.ProcessId -Force -ErrorAction SilentlyContinue
            }
    } catch {
        Write-Warning "Could not inspect Gradle daemon processes during cleanup."
    }

    Start-Sleep -Milliseconds $WaitMilliseconds
}

function Test-FabricModJar {
    param(
        [Parameter(Mandatory = $true)][string]$Path,
        [Parameter(Mandatory = $true)][string]$ExpectedModId
    )

    if (-not (Test-Path $Path)) { return $false }
    $Archive = $null
    try {
        $Archive = [System.IO.Compression.ZipFile]::OpenRead($Path)
        $MetadataEntry = $Archive.GetEntry("fabric.mod.json")
        if ($null -eq $MetadataEntry) { return $false }
        $Reader = New-Object System.IO.StreamReader($MetadataEntry.Open())
        try {
            $Metadata = $Reader.ReadToEnd() | ConvertFrom-Json
        } finally {
            $Reader.Dispose()
        }
        return $Metadata.id -eq $ExpectedModId
    } catch {
        return $false
    } finally {
        if ($null -ne $Archive) { $Archive.Dispose() }
    }
}

function Download-FabricModIfMissing {
    param(
        [Parameter(Mandatory = $true)][string]$Name,
        [Parameter(Mandatory = $true)][string[]]$Urls,
        [Parameter(Mandatory = $true)][string]$Destination,
        [Parameter(Mandatory = $true)][string]$ExpectedModId
    )

    if (Test-FabricModJar -Path $Destination -ExpectedModId $ExpectedModId) {
        Write-Host "$Name is already cached."
        return
    }

    Remove-Item $Destination -Force -ErrorAction SilentlyContinue
    New-Item -ItemType Directory -Force -Path (Split-Path -Parent $Destination) | Out-Null
    $Temporary = "$Destination.download"

    foreach ($Url in $Urls) {
        Remove-Item $Temporary -Force -ErrorAction SilentlyContinue
        try {
            Write-Host "Downloading $Name from its official release..."
            Invoke-WebRequest -Uri $Url -OutFile $Temporary -UseBasicParsing
            if (Test-FabricModJar -Path $Temporary -ExpectedModId $ExpectedModId) {
                Move-Item -Path $Temporary -Destination $Destination -Force
                return
            }
            Write-Warning "The downloaded file was not the expected Fabric mod. Trying the next official mirror."
        } catch {
            Write-Warning "Download failed from $Url. Trying the next official mirror."
        }
    }

    Remove-Item $Temporary -Force -ErrorAction SilentlyContinue
    throw "Could not download a valid $Name JAR. Check your internet connection and run BUILD.bat again."
}

if (-not (Test-Path $GradleExe)) {
    New-Item -ItemType Directory -Force -Path $GradleRoot | Out-Null
    $Zip = Join-Path $GradleRoot "gradle-$GradleVersion-bin.zip"
    Write-Host "Downloading Gradle $GradleVersion once to the shared cache..."
    Invoke-WebRequest "https://services.gradle.org/distributions/gradle-$GradleVersion-bin.zip" -OutFile $Zip -UseBasicParsing
    Expand-Archive -Path $Zip -DestinationPath $GradleRoot -Force
    Remove-Item $Zip -Force
}

$ScriptExitCode = 0

# Stop any older Gradle daemon before opening Loom's project-local cache.
# This releases handles left behind by an earlier build folder.
Stop-LegendsGradleProcesses -WaitMilliseconds 500

Push-Location $ProjectRoot
try {
    & $GradleExe build --build-cache --no-daemon --no-watch-fs
    $BuildExitCode = $LASTEXITCODE
    if ($BuildExitCode -ne 0) {
        $ScriptExitCode = $BuildExitCode
        throw "Gradle build failed with exit code $BuildExitCode."
    }

    $BuiltJar = Get-ChildItem -Path (Join-Path $ProjectRoot "build\libs") -Filter "legendsrpg-jei-*.jar" -File |
        Where-Object { $_.Name -notlike "*-sources.jar" } |
        Sort-Object LastWriteTime -Descending |
        Select-Object -First 1

    if ($null -eq $BuiltJar) {
        throw "The build completed but the distributable JAR was not found."
    }

    $RequiredEntries = @(
        "META-INF/jars/jei-26.2-fabric-30.48.0.244.jar"
    )
    $JarEntries = & jar tf $BuiltJar.FullName
    if ($LASTEXITCODE -ne 0) {
        throw "Could not inspect the built JAR."
    }
    foreach ($RequiredEntry in $RequiredEntries) {
        if ($JarEntries -notcontains $RequiredEntry) {
            throw "The built JAR is missing bundled dependency: $RequiredEntry"
        }
    }

    Write-Host ""
    Write-Host "ONE-FILE BUILD READY:" -ForegroundColor Green
    Write-Host $BuiltJar.FullName -ForegroundColor Cyan
    Write-Host ""
    Write-Host "Distribute only that JAR. Players place it in their Fabric 26.2 mods folder."
    Write-Host "JEI, Fabric API, and the LegendsRPG defaults are included."
} catch {
    if ($ScriptExitCode -eq 0) { $ScriptExitCode = 1 }
    Write-Error $_
} finally {
    Pop-Location

    # Force Gradle's single-use daemon to exit and release Loom's project-local mapping JARs.
    Stop-LegendsGradleProcesses -WaitMilliseconds 1500
}

exit $ScriptExitCode
