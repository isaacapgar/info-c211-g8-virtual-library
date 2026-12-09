param([string]$JdkHome = $env:JAVA_HOME)

$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path -Parent $PSScriptRoot
if ([string]::IsNullOrWhiteSpace($JdkHome)) {
    $compiler = Get-Command javac -ErrorAction Stop
    $JdkHome = Split-Path -Parent (Split-Path -Parent $compiler.Source)
}
$classes = Join-Path $projectRoot 'build\team-readiness'
New-Item -ItemType Directory -Force -Path $classes | Out-Null
$sources = @(
    (Join-Path $projectRoot 'src\virtuallibrary\Book.java'),
    (Join-Path $projectRoot 'src\virtuallibrary\Library.java'),
    (Join-Path $projectRoot 'test\virtuallibrary\TeamModelReadiness.java')
)
& (Join-Path $JdkHome 'bin\javac.exe') --release 8 -Xlint:all,-options -Werror -d $classes @sources
if ($LASTEXITCODE -ne 0) { throw 'Team model compilation failed.' }
& (Join-Path $JdkHome 'bin\java.exe') -cp $classes virtuallibrary.TeamModelReadiness
if ($LASTEXITCODE -ne 0) {
    throw 'Team model is not ready for final integration. See the named checks above.'
}
