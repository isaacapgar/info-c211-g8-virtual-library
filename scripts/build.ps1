param([string]$JdkHome = $env:JAVA_HOME)

$ErrorActionPreference = 'Stop'
if (-not $JdkHome) {
    $JdkHome = Split-Path -Parent (Split-Path -Parent (Get-Command javac).Source)
}
$javac = Join-Path $JdkHome 'bin\javac.exe'
$java = Join-Path $JdkHome 'bin\java.exe'
$jar = Join-Path $JdkHome 'bin\jar.exe'
$root = Split-Path -Parent $PSScriptRoot
$stage = Join-Path $root ('build\' + [guid]::NewGuid().ToString('N'))
$classes = Join-Path $stage 'classes'
$tests = Join-Path $stage 'tests'
$dist = Join-Path $root 'dist'
New-Item -ItemType Directory -Force -Path $classes, $tests, $dist | Out-Null
$sources = (Get-ChildItem "$root\src\virtuallibrary\*.java").FullName
& $javac --release 8 -Xlint:all,-options -Werror -d $classes @sources
if ($LASTEXITCODE) { throw 'Project compilation failed.' }
& $javac --release 8 -Xlint:all,-options -Werror -cp $classes -d $tests "$root\test\virtuallibrary\LibraryWindowTest.java"
if ($LASTEXITCODE) { throw 'Test compilation failed.' }
& $java '-Djava.awt.headless=true' -cp "$classes;$tests" virtuallibrary.LibraryWindowTest
if ($LASTEXITCODE) { throw 'Tests failed.' }
& $jar cfe "$stage\VirtualLibrary.jar" virtuallibrary.LibraryWindow -C $classes .
if ($LASTEXITCODE) { throw 'Packaging failed.' }
Copy-Item -LiteralPath "$stage\VirtualLibrary.jar" -Destination $dist -Force
Write-Output "Built $dist\VirtualLibrary.jar"
