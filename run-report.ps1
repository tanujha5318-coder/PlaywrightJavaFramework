param(
    [string]$Tests = ""
)

$ErrorActionPreference = "Stop"
$projectDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$reportPath = Join-Path $projectDir "target/report/report.html"

function Find-MavenCommand {
    $candidates = @()

    $mvnPath = Get-Command mvn -ErrorAction SilentlyContinue
    if ($mvnPath) {
        return $mvnPath.Source
    }

    $candidates += Join-Path $env:USERPROFILE ".vscode\extensions\oracle.oracle-java-26.0.0\nbcode\java\maven\bin\mvn.cmd"
    $candidates += Join-Path $env:USERPROFILE "\.vscode\extensions\oracle.oracle-java-26.0.0\nbcode\java\maven\bin\mvn"

    foreach ($candidate in $candidates) {
        if (Test-Path $candidate) {
            return $candidate
        }
    }

    throw "Maven was not found. Please install Maven or add it to PATH."
}

Push-Location $projectDir
try {
    $mavenCommand = Find-MavenCommand
    $arguments = @("test")

    if ($Tests -and $Tests.Trim().Length -gt 0) {
        $arguments += "-Dtest=$Tests"
    }

    Write-Host "Running tests with Maven..."
    & $mavenCommand @arguments
    $exitCode = $LASTEXITCODE

    if (Test-Path $reportPath) {
        Write-Host "Opening report: $reportPath"
        Start-Process $reportPath
    }
    else {
        Write-Warning "Report file was not found at $reportPath"
    }

    exit $exitCode
}
finally {
    Pop-Location
}
