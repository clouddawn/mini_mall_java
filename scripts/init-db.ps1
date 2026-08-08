<#
Initialize MySQL databases for Mini Mall (Java):
  - Create mini_mall / mini_mall_test (utf8mb4)
  - Create app user mini_mall (default password mini_mall123, overridable)
  - Apply backend/src/main/resources/schema.sql to both databases

Usage:
  powershell -ExecutionPolicy Bypass -File scripts/init-db.ps1 -RootPassword "your root password"
#>
param(
    [Parameter(Mandatory = $true)][string]$RootPassword,
    [string]$MySqlBin = 'D:\software\mysql\bin',
    [string]$DbName = 'mini_mall',
    [string]$TestDbName = 'mini_mall_test',
    [string]$AppUser = 'mini_mall',
    [string]$AppPassword = 'mini_mall123'
)

$ErrorActionPreference = 'Stop'
$mysql = Join-Path $MySqlBin 'mysql.exe'
if (-not (Test-Path $mysql)) { throw "MySQL client not found: $mysql" }

$schema = Resolve-Path (Join-Path $PSScriptRoot '..\backend\src\main\resources\schema.sql')
$rootArgs = @('-uroot', "-p$RootPassword", '-h127.0.0.1', '-P3306')

Write-Host 'Creating databases and app user...'
$sql = @"
CREATE DATABASE IF NOT EXISTS ``$DbName`` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS ``$TestDbName`` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER IF NOT EXISTS '$AppUser'@'localhost' IDENTIFIED BY '$AppPassword';
CREATE USER IF NOT EXISTS '$AppUser'@'127.0.0.1' IDENTIFIED BY '$AppPassword';
GRANT ALL PRIVILEGES ON ``$DbName``.* TO '$AppUser'@'localhost';
GRANT ALL PRIVILEGES ON ``$DbName``.* TO '$AppUser'@'127.0.0.1';
GRANT ALL PRIVILEGES ON ``$TestDbName``.* TO '$AppUser'@'localhost';
GRANT ALL PRIVILEGES ON ``$TestDbName``.* TO '$AppUser'@'127.0.0.1';
FLUSH PRIVILEGES;
"@
& $mysql @rootArgs -e $sql
if ($LASTEXITCODE -ne 0) { throw 'Failed to create databases/user' }

foreach ($db in @($DbName, $TestDbName)) {
    Write-Host "Applying schema to $db ..."
    Get-Content -Raw $schema | & $mysql @rootArgs --default-character-set=utf8mb4 $db
    if ($LASTEXITCODE -ne 0) { throw "Failed to apply schema to $db" }
}

# Write local config (git-ignored) for the backend
$localYml = Join-Path $PSScriptRoot '..\backend\src\main\resources\application-local.yml'
if (-not (Test-Path $localYml)) {
    $content = "spring:`n  datasource:`n    username: $AppUser`n    password: `"$AppPassword`"`n"
    [System.IO.File]::WriteAllText($localYml, $content, [System.Text.UTF8Encoding]::new($false))
}

Write-Host 'Done: mini_mall and mini_mall_test are ready.'
