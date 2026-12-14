$ErrorActionPreference = "Stop"

if (-not (Test-Path "keystore.properties")) {
    throw "keystore.properties is missing. See README.md for the signing key details."
}

docker build -t fixvolume-build .
if ($LASTEXITCODE -ne 0) { throw "Docker image build failed." }

docker run --rm -v "${PWD}:/workspace" -w /workspace fixvolume-build `
    gradle --no-daemon clean assembleRelease
if ($LASTEXITCODE -ne 0) { throw "Gradle build failed." }

Copy-Item "app\build\outputs\apk\release\app-release.apk" "FixVolume.apk" -Force
Write-Host ""
Write-Host "Built: $PWD\FixVolume.apk" -ForegroundColor Green
