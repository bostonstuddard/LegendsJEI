# Windows PowerShell 5.1. Keep Java selection local to this build.
$ErrorActionPreference = 'Stop'
$ProjectRoot = $PSScriptRoot
$CacheBase = if ($env:LOCALAPPDATA) {
    Join-Path $env:LOCALAPPDATA 'LegendsRPG-JEI'
} else {
    Join-Path $env:USERPROFILE '.legendsrpg-jei'
}

$GradleVersion = '9.5.1'
$GradleHome = Join-Path $CacheBase "gradle\gradle-$GradleVersion"
$GradleExe = Join-Path $GradleHome 'bin\gradle.bat'
$PortableJdk = Join-Path $CacheBase 'java\jdk-25.0.5.1+2'

Add-Type -AssemblyName System.IO.Compression.FileSystem

function Test-LegendsJdk25 {
    param([string]$Directory)

    if ([string]::IsNullOrWhiteSpace($Directory)) { return $false }
    foreach ($File in 'release', 'bin/java.exe', 'bin/javac.exe', 'bin/jar.exe') {
        if (-not [IO.File]::Exists([IO.Path]::Combine($Directory, $File))) { return $false }
    }
    $Release = Get-Content -LiteralPath (Join-Path $Directory 'release') -Raw -ErrorAction SilentlyContinue
    return ($Release -match '(?m)^JAVA_VERSION="25(?:[.+-]|")')
}

function Find-LegendsJdk25 {
    # A full JDK is required. Ignore Java 8, older JDKs and launcher-only runtimes.
    foreach ($Candidate in @($env:JAVA_25_HOME, $env:JAVA_HOME_25_X64, $env:JDK_25_HOME,
                             $env:JAVA_HOME, $env:JDK_HOME, $PortableJdk)) {
        if ($Candidate) {
            $Directory = $Candidate.Trim().Trim('"')
            if (Test-LegendsJdk25 $Directory) { return $Directory }
        }
    }

    foreach ($Compiler in (Get-Command javac.exe -All -CommandType Application -ErrorAction SilentlyContinue)) {
        $Directory = Split-Path -Parent (Split-Path -Parent $Compiler.Source)
        if (Test-LegendsJdk25 $Directory) { return $Directory }
    }

    $Roots = @()
    if ($env:USERPROFILE) {
        $Roots += Join-Path $env:USERPROFILE '.jdks'
        $Roots += Join-Path $env:USERPROFILE '.gradle\jdks'
    }
    if ($env:GRADLE_USER_HOME) { $Roots += Join-Path $env:GRADLE_USER_HOME 'jdks' }
    foreach ($Parent in @($env:ProgramW6432, $env:ProgramFiles, "$env:LOCALAPPDATA\Programs")) {
        if (-not $Parent) { continue }
        foreach ($Vendor in 'Eclipse Adoptium', 'Java', 'Microsoft', 'Amazon Corretto', 'Zulu', 'BellSoft', 'OpenJDK') {
            $Roots += Join-Path $Parent $Vendor
        }
    }
    foreach ($Root in ($Roots | Select-Object -Unique)) {
        if (-not [IO.Directory]::Exists($Root)) { continue }
        foreach ($Folder in (Get-ChildItem -LiteralPath $Root -Directory -ErrorAction SilentlyContinue)) {
            if (Test-LegendsJdk25 $Folder.FullName) { return $Folder.FullName }
        }
    }
}

function Install-LegendsBuildTool {
    param([string]$Name, [string]$Url, [string]$Sha256, [string]$Destination)

    # Extract into a private staging folder. A failed download never becomes a cached tool.
    $Parent = Split-Path -Parent $Destination
    $Work = Join-Path $Parent ([Guid]::NewGuid().ToString('N'))
    $Zip = Join-Path $Work 'download.zip'
    $Unpacked = Join-Path $Work 'unpacked'
    $Tool = Join-Path $Unpacked (Split-Path -Leaf $Destination)
    [IO.Directory]::CreateDirectory($Work) | Out-Null
    $ProgressPreference = 'SilentlyContinue'
    $OldProtocol = [Net.ServicePointManager]::SecurityProtocol
    try {
        [Net.ServicePointManager]::SecurityProtocol = $OldProtocol -bor [Net.SecurityProtocolType]::Tls12
        Write-Host "Downloading $Name once for LegendsJEI..."
        Invoke-WebRequest -Uri $Url -OutFile $Zip -UseBasicParsing
        if ((Get-FileHash -LiteralPath $Zip -Algorithm SHA256).Hash -ne $Sha256) {
            throw "SHA-256 verification failed for $Name."
        }
        [IO.Compression.ZipFile]::ExtractToDirectory($Zip, $Unpacked)
        [IO.Directory]::Move($Tool, $Destination)
    } finally {
        [Net.ServicePointManager]::SecurityProtocol = $OldProtocol
        Remove-Item -LiteralPath $Work -Recurse -Force -ErrorAction SilentlyContinue
    }
}

$OldJavaHome = $env:JAVA_HOME
$OldPath = $env:PATH
$ScriptExitCode = 0
Push-Location -LiteralPath $ProjectRoot
try {
    $JdkHome = Find-LegendsJdk25
    if (-not $JdkHome) {
        try {
            $JdkUrl = 'https://github.com/adoptium/temurin25-binaries/releases/download/jdk-25.0.5.1%2B2/OpenJDK25U-jdk_x64_windows_hotspot_25.0.5.1_2.zip'
            $JdkHash = '849d380ab0a64d9098e7d3a2de28beb73841c3b255c8284f019ccd8748c5eb5b'
            Install-LegendsBuildTool 'Temurin JDK 25 for Windows x64' $JdkUrl $JdkHash $PortableJdk
            if (-not (Test-LegendsJdk25 $PortableJdk)) { throw 'Incomplete JDK 25 archive.' }
            $JdkHome = $PortableJdk
        } catch {
            throw "Could not prepare JDK 25. $($_.Exception.Message) Set JAVA_25_HOME to a JDK 25 directory and rerun BUILD.bat."
        }
    }

    # Gradle's launcher, daemon and compilation toolchain all need the same JDK.
    $JdkHome = (Get-Item -LiteralPath $JdkHome).FullName
    $env:JAVA_HOME = $JdkHome
    $env:PATH = (Join-Path $JdkHome 'bin') + [IO.Path]::PathSeparator + $OldPath
    Write-Host "Using JDK 25 from $JdkHome" -ForegroundColor Cyan
    & (Join-Path $JdkHome 'bin\javac.exe') -version
    if ($LASTEXITCODE -ne 0) { throw 'The selected Java compiler could not start.' }

    if (-not (Test-Path -LiteralPath $GradleExe -PathType Leaf)) {
        $GradleUrl = "https://services.gradle.org/distributions/gradle-$GradleVersion-bin.zip"
        $GradleHash = 'bafc141b619ad6350fd975fc903156dd5c151998cc8b058e8c1044ab5f7b031f'
        Install-LegendsBuildTool "Gradle $GradleVersion" $GradleUrl $GradleHash $GradleHome
    }

    # Override stale org.gradle.java.home values without editing user properties.
    $GradleArgs = @(
        "-Dorg.gradle.java.home=$JdkHome"
        "-Porg.gradle.java.installations.paths=$JdkHome"
        'build', '--build-cache', '--no-daemon', '--no-watch-fs'
    )
    & $GradleExe @GradleArgs
    if ($LASTEXITCODE -ne 0) {
        $ScriptExitCode = $LASTEXITCODE
        throw "Gradle build failed with exit code $ScriptExitCode."
    }

    $Manifest = Get-Content -Raw -LiteralPath (Join-Path $ProjectRoot 'update-dev.json') | ConvertFrom-Json
    $BuiltJar = Get-Item -LiteralPath (Join-Path $ProjectRoot ("build\libs\" + $Manifest.jarName))
    if ((Get-FileHash -LiteralPath $BuiltJar.FullName -Algorithm SHA256).Hash -ne $Manifest.sha256) {
        throw 'The distributable JAR does not match the updater checksum.'
    }

    $Archive = [IO.Compression.ZipFile]::OpenRead($BuiltJar.FullName)
    try {
        $RequiredEntry = 'META-INF/jars/jei-26.2-fabric-30.48.0.244.jar'
        if ($null -eq $Archive.GetEntry($RequiredEntry)) {
            throw "The built JAR is missing $RequiredEntry."
        }
    } finally {
        $Archive.Dispose()
    }

    Write-Host ''
    Write-Host 'ONE-FILE BUILD READY' -ForegroundColor Green
    Write-Host $BuiltJar.FullName -ForegroundColor Cyan
    Write-Host 'Distribute only that JAR. Players place it in their Fabric 26.2 mods folder.'
    Write-Host 'JEI, Fabric API, and the LegendsRPG defaults are included.'
} catch {
    if ($ScriptExitCode -eq 0) { $ScriptExitCode = 1 }
    Write-Host $_.Exception.Message -ForegroundColor Red
} finally {
    $env:JAVA_HOME = $OldJavaHome
    $env:PATH = $OldPath
    Pop-Location
}

exit $ScriptExitCode
