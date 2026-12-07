@REM Licensed to the Apache Software Foundation (ASF) under one
@REM or more contributor license agreements.  See the NOTICE file
@REM distributed with this work for additional information
@REM regarding copyright ownership.  The ASF licenses this file
@REM to you under the Apache License, Version 2.0 (the
@REM "License"); you may not use this file except in compliance
@REM with the License.  You may obtain a copy of the License at
@REM
@REM   http://www.apache.org/licenses/LICENSE-2.0
@REM
@REM Unless required by applicable law or agreed to in writing,
@REM software distributed under the License is distributed on an
@REM "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
@REM KIND, either express or implied.  See the License for the
@REM specific language governing permissions and limitations
@REM under the License.
@echo off
setlocal

set "WRAPPER_DIR=%~dp0"
powershell -NoProfile -ExecutionPolicy Bypass -Command ^
  "$ErrorActionPreference = 'Stop'; " ^
  "$propsFile = Join-Path '%WRAPPER_DIR%' '.mvn\wrapper\maven-wrapper.properties'; " ^
  "$props = Get-Content -LiteralPath $propsFile | Where-Object { $_ -match '=' -and -not $_.StartsWith('#') }; " ^
  "$distUrl = ($props | Where-Object { $_ -match '^distributionUrl=' } | Select-Object -First 1) -replace '^distributionUrl=', '' -replace '\\:', ':'; " ^
  "$zipName = [System.IO.Path]::GetFileName($distUrl); " ^
  "$baseName = $zipName -replace '-bin\.zip$', '' -replace '\.zip$', ''; " ^
  "$sha = [System.BitConverter]::ToString([System.Security.Cryptography.SHA256]::Create().ComputeHash([System.Text.Encoding]::UTF8.GetBytes($distUrl))).Replace('-', '').ToLower().Substring(0, 8); " ^
  "$m2User = if ($env:MAVEN_USER_HOME) { $env:MAVEN_USER_HOME } else { Join-Path $env:USERPROFILE '.m2' }; " ^
  "$targetDir = Join-Path $m2User (Join-Path 'wrapper\dists' (Join-Path $baseName $sha)); " ^
  "$mvnCmd = Get-ChildItem -LiteralPath $targetDir -Recurse -Filter 'mvn.cmd' -ErrorAction SilentlyContinue | Select-Object -First 1; " ^
  "if (-not $mvnCmd) { " ^
  "  if (Test-Path -LiteralPath $targetDir) { Remove-Item -LiteralPath $targetDir -Recurse -Force }; " ^
  "  New-Item -ItemType Directory -Force -Path $targetDir | Out-Null; " ^
  "  $zipPath = Join-Path $targetDir $zipName; " ^
  "  Write-Host ('Downloading Maven from ' + $distUrl); " ^
  "  [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; " ^
  "  Invoke-WebRequest -Uri $distUrl -OutFile $zipPath -UseBasicParsing; " ^
  "  Add-Type -AssemblyName System.IO.Compression.FileSystem; " ^
  "  [System.IO.Compression.ZipFile]::ExtractToDirectory($zipPath, $targetDir); " ^
  "  Remove-Item -LiteralPath $zipPath -Force; " ^
  "  $mvnCmd = Get-ChildItem -LiteralPath $targetDir -Recurse -Filter 'mvn.cmd' | Select-Object -First 1; " ^
  "} " ^
  "$env:MAVEN_PROJECTBASEDIR = ('%WRAPPER_DIR%').TrimEnd('\'); " ^
  "& $mvnCmd.FullName %*; exit $LASTEXITCODE"
exit /b %ERRORLEVEL%
