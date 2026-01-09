@REM ----------------------------------------------------------------------------
@REM Licensed to the Apache Software Foundation (ASF) under one
@REM or more contributor license agreements.  See the NOTICE file
@REM distributed with this work for additional information
@REM regarding copyright ownership.  The ASF licenses this file
@REM to you under the Apache License, Version 2.0 (the
@REM "License"); you may not use this file except in compliance
@REM with the License.  You may obtain a copy of the License at
@REM
@REM    http://www.apache.org/licenses/LICENSE-2.0
@REM
@REM Unless required by applicable law or agreed to in writing,
@REM software distributed under the License is distributed on an
@REM "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
@REM KIND, either express or implied.  See the License for the
@REM specific language governing permissions and limitations
@REM under the License.
@REM ----------------------------------------------------------------------------

@REM Maven Wrapper script for Windows
@REM This script will download and install Maven automatically

@echo off

set MAVEN_VERSION=3.9.6
set MAVEN_DOWNLOAD_URL=https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/%MAVEN_VERSION%/apache-maven-%MAVEN_VERSION%-bin.zip

if not exist .mvn\wrapper mkdir .mvn\wrapper

echo Downloading Maven %MAVEN_VERSION%...
powershell -Command "& {Invoke-WebRequest -Uri '%MAVEN_DOWNLOAD_URL%' -OutFile '.mvn\wrapper\maven.zip'}"

echo Extracting Maven...
powershell -Command "& {Expand-Archive -Path '.mvn\wrapper\maven.zip' -DestinationPath '.mvn\wrapper' -Force}"

echo Maven installed successfully!
echo.
echo Usage:
echo   mvnw.cmd clean install
echo   mvnw.cmd spring-boot:run
echo   mvnw.cmd test

set MAVEN_HOME=%~dp0.mvn\wrapper\apache-maven-%MAVEN_VERSION%
set PATH=%MAVEN_HOME%\bin;%PATH%

"%MAVEN_HOME%\bin\mvn.cmd" %*
