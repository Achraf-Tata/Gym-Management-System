param(
    [Parameter(Mandatory)]
    [ValidateSet('javafx:run', 'spring-boot:run')]
    [string]$MavenGoal,
    [string]$MySqlUser,
    [int]$MySqlPort
)

$projectRoot = Split-Path -Parent $PSScriptRoot

$mysql = Get-Command mysql.exe -CommandType Application -ErrorAction SilentlyContinue
if (-not $mysql) {
    throw 'Add the MySQL bin directory to PATH and open a new PowerShell window.'
}

$javaPath = if ($env:JAVA_HOME) { Join-Path $env:JAVA_HOME 'bin/java.exe' } else { 'java.exe' }
$java = Get-Command $javaPath -CommandType Application -ErrorAction SilentlyContinue
$javaVersion = if ($java) { & $java.Source --version | Select-Object -First 1 }
if ($javaVersion -notmatch '^(java|openjdk) 17(\.|\s|$)') {
    throw 'Set JAVA_HOME to your JDK 17 installation before running this script.'
}

$schema = Get-Content -LiteralPath (Join-Path $projectRoot 'src/main/resources/db/schema.sql') -Raw -Encoding UTF8 -ErrorAction Stop
$setupSql = "CREATE DATABASE IF NOT EXISTS gym_management;`nUSE gym_management;`n$schema"
$OutputEncoding = [System.Text.UTF8Encoding]::new($false)

$savedEnvironment = @{}
foreach ($name in 'MYSQL_PWD', 'GYM_DB_URL', 'GYM_DB_USER', 'GYM_DB_PASSWORD') {
    $savedEnvironment[$name] = (Get-Item -LiteralPath "Env:$name" -ErrorAction SilentlyContinue).Value
}

$password = Read-Host "MySQL password for $MySqlUser" -AsSecureString
Push-Location -LiteralPath $projectRoot
try {
    $env:MYSQL_PWD = [System.Net.NetworkCredential]::new('', $password).Password
    $setupSql | & $mysql.Source --no-defaults --protocol=TCP --host=127.0.0.1 --port=$MySqlPort --user=$MySqlUser --connect-timeout=5 --batch --default-character-set=utf8mb4
    if ($LASTEXITCODE -ne 0) {
        throw 'MySQL setup failed. Check the MySQL error above before trying again.'
    }

    $env:GYM_DB_URL = "jdbc:mysql://127.0.0.1:${MySqlPort}/gym_management?useSSL=false&allowPublicKeyRetrieval=true"
    $env:GYM_DB_USER = $MySqlUser
    $env:GYM_DB_PASSWORD = $env:MYSQL_PWD
    $env:MYSQL_PWD = $savedEnvironment['MYSQL_PWD']

    & .\mvnw.cmd $MavenGoal
    if ($LASTEXITCODE -ne 0) {
        throw "Maven goal '$MavenGoal' failed. Check the output above."
    }
} finally {
    foreach ($name in $savedEnvironment.Keys) {
        Set-Item -LiteralPath "Env:$name" -Value $savedEnvironment[$name]
    }
    Pop-Location
    $password.Dispose()
}
