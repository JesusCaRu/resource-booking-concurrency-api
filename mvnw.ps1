param (
    [Parameter(ValueFromRemainingArguments = $true)]
    [string[]]$MavenArgs
)

$ErrorActionPreference = "Stop"
$MavenVersion = "3.9.6"
$MvnHome = "$PSScriptRoot\.mvn\apache-maven-$MavenVersion"
$MvnZip = "$PSScriptRoot\.mvn\apache-maven-$MavenVersion-bin.zip"
$MvnCmd = "$MvnHome\bin\mvn.cmd"

if (-not (Test-Path $MvnCmd)) {
    Write-Host "Downloading Apache Maven $MavenVersion..."
    [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
    if (-not (Test-Path $MvnZip)) {
        Invoke-WebRequest -Uri "https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/$MavenVersion/apache-maven-$MavenVersion-bin.zip" -OutFile $MvnZip
    }
    Write-Host "Extracting Maven package..."
    Expand-Archive -Path $MvnZip -DestinationPath "$PSScriptRoot\.mvn" -Force
}

& $MvnCmd @MavenArgs
