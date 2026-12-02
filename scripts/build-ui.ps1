param(
    [string]$JdkHome = $env:JAVA_HOME
)

$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path -Parent $PSScriptRoot
if ([string]::IsNullOrWhiteSpace($JdkHome)) {
    $compiler = Get-Command javac -ErrorAction Stop
    $JdkHome = Split-Path -Parent (Split-Path -Parent $compiler.Source)
}
$javacPath = Join-Path $JdkHome 'bin\javac.exe'
$javaPath = Join-Path $JdkHome 'bin\java.exe'
$jarPath = Join-Path $JdkHome 'bin\jar.exe'
foreach ($toolPath in @($javacPath, $javaPath, $jarPath)) {
    if (-not (Test-Path -LiteralPath $toolPath -PathType Leaf)) {
        throw "JDK tool missing: $toolPath. Pass -JdkHome with the JDK installation folder."
    }
}
$uiClasses = Join-Path $projectRoot 'build\ui'
$testClasses = Join-Path $projectRoot 'build\ui-tests'
$dist = Join-Path $projectRoot 'dist'
New-Item -ItemType Directory -Force -Path $uiClasses, $testClasses, $dist | Out-Null
$sources = @(
    (Join-Path $projectRoot 'src\virtuallibrary\LibraryWindow.java'),
    (Join-Path $projectRoot 'preview\virtuallibrary\preview\PreviewCatalog.java'),
    (Join-Path $projectRoot 'preview\virtuallibrary\preview\PreviewMain.java')
)
& $javacPath --release 8 -Xlint:all,-options -Werror -d $uiClasses @sources
if ($LASTEXITCODE -ne 0) { throw 'UI compilation failed.' }
& $javacPath --release 8 -Xlint:all,-options -Werror -cp $uiClasses -d $testClasses (Join-Path $projectRoot 'test\virtuallibrary\LibraryWindowTest.java')
if ($LASTEXITCODE -ne 0) { throw 'UI test compilation failed.' }
& $javaPath '-Djava.awt.headless=true' -cp "$uiClasses;$testClasses" virtuallibrary.LibraryWindowTest
if ($LASTEXITCODE -ne 0) { throw 'UI tests failed.' }
$previewJar = Join-Path $dist 'virtual-library-ui-preview.jar'
& $jarPath cfe $previewJar virtuallibrary.preview.PreviewMain -C $uiClasses .
if ($LASTEXITCODE -ne 0) { throw 'Preview JAR packaging failed.' }
Write-Output "Preview built: $previewJar"
Write-Output 'This preview uses temporary fixture data, not the unfinished team model.'
