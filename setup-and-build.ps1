# One-time setup + build for the ADHD self-check app. No admin rights needed.
# Downloads JDK 17, Android command-line tools + SDK 35, and Gradle into %USERPROFILE%\dev-tools,
# asks YOU to accept the Android SDK licence, then builds the debug APK and runs the unit tests.
# Run from this folder:  powershell -ExecutionPolicy Bypass -File .\setup-and-build.ps1

$ErrorActionPreference = "Stop"
$ProgressPreference = "SilentlyContinue"
$tools = Join-Path $env:USERPROFILE "dev-tools"
$project = $PSScriptRoot
New-Item -ItemType Directory -Force $tools | Out-Null

function Get-Zip($url, $zip, $dest) {
    if (-not (Test-Path $zip)) { Write-Host "Downloading $url"; Invoke-WebRequest $url -OutFile $zip }
    Write-Host "Unpacking $zip"; Expand-Archive $zip -DestinationPath $dest -Force
}

# 1. JDK 17 (Eclipse Temurin)
$jdk = Get-ChildItem $tools -Directory -Filter "jdk-17*" -ErrorAction SilentlyContinue | Select-Object -First 1
if (-not $jdk) {
    Get-Zip "https://api.adoptium.net/v3/binary/latest/17/ga/windows/x64/jdk/hotspot/normal/eclipse" "$tools\jdk17.zip" $tools
    $jdk = Get-ChildItem $tools -Directory -Filter "jdk-17*" | Select-Object -First 1
}
$env:JAVA_HOME = $jdk.FullName
$env:Path = "$($jdk.FullName)\bin;$env:Path"

# 2. Android command-line tools -> sdk\cmdline-tools\latest
$sdk = "$tools\android-sdk"
$sdkmanager = "$sdk\cmdline-tools\latest\bin\sdkmanager.bat"
if (-not (Test-Path $sdkmanager)) {
    Get-Zip "https://dl.google.com/android/repository/commandlinetools-win-11076708_latest.zip" "$tools\cmdline-tools.zip" "$tools\cmdline-tmp"
    New-Item -ItemType Directory -Force "$sdk\cmdline-tools" | Out-Null
    Move-Item "$tools\cmdline-tmp\cmdline-tools" "$sdk\cmdline-tools\latest"
    Remove-Item "$tools\cmdline-tmp" -Recurse -Force
}
$env:ANDROID_HOME = $sdk

# 3. Licence: you read and answer the prompts yourself (type y).
& $sdkmanager --sdk_root=$sdk --licenses
& $sdkmanager --sdk_root=$sdk "platform-tools" "platforms;android-35" "build-tools;35.0.0"

# 4. Gradle
$gradleHome = "$tools\gradle-8.11.1"
if (-not (Test-Path $gradleHome)) {
    Get-Zip "https://services.gradle.org/distributions/gradle-8.11.1-bin.zip" "$tools\gradle.zip" $tools
}

# 5. Build
Set-Location $project
"sdk.dir=$($sdk -replace '\\','\\')" | Out-File -Encoding ascii local.properties
# Note: gradlew.bat breaks on the "&" in this folder's name, so the installed Gradle is used directly.
& "$gradleHome\bin\gradle.bat" testDebugUnitTest assembleDebug --console=plain
if ($LASTEXITCODE -ne 0) { throw "Build or tests failed (see output above)." }
Copy-Item "$project\app\build\outputs\apk\debug\app-debug.apk" "$project\adhd-self-check-beta.apk" -Force
Write-Host "Done: $project\adhd-self-check-beta.apk"
Write-Host "Test report: $project\app\build\reports\tests\testDebugUnitTest\index.html"
