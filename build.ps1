#Requires -Version 7.3
param([string]$Sdk=$env:ANDROID_HOME, [string]$Platform="android-37.0", [string]$Tools="37.0.0")
$ErrorActionPreference="Stop"
$PSNativeCommandUseErrorActionPreference=$true
if (!$Sdk -or !$env:JAVA_HOME) {throw "Set ANDROID_HOME and JAVA_HOME first."}
$j=Join-Path $env:JAVA_HOME bin
$bt=Join-Path $Sdk "build-tools/$Tools"
$api=Join-Path $Sdk "platforms/$Platform/android.jar"
Push-Location $PSScriptRoot
try {
 $tmp=Join-Path 'build' ([guid]::NewGuid().ToString("N"))
 New-Item -ItemType Directory -Path "$tmp/classes","$tmp/dex" -Force | Out-Null
 $sources=(Get-ChildItem src/*.java).FullName
 & "$j/javac.exe" -encoding UTF-8 --release 8 -cp $api -d "$tmp/classes" @sources
 & "$j/jar.exe" cf "$tmp/app.jar" -C "$tmp/classes" .
 & "$bt/d8.bat" --min-api 31 --lib $api --output "$tmp/dex" "$tmp/app.jar"
 & "$bt/aapt2.exe" link -o "$tmp/temp.apk" -I $api --manifest AndroidManifest.xml
 & "$j/jar.exe" uf "$tmp/temp.apk" -C "$tmp/dex" classes.dex
 & "$bt/zipalign.exe" -f 4 "$tmp/temp.apk" build/NavHold-unsigned.apk
 & "$bt/zipalign.exe" -c 4 build/NavHold-unsigned.apk
 Write-Host "Unsigned APK: build/NavHold-unsigned.apk"
} finally {Pop-Location}
