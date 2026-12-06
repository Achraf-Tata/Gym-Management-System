param(
    [string]$MySqlUser = 'root',
    [ValidateRange(1, 65535)]
    [int]$MySqlPort = 3306
)

& (Join-Path $PSScriptRoot 'scripts/run-local.ps1') -MavenGoal 'spring-boot:run' -MySqlUser $MySqlUser -MySqlPort $MySqlPort
