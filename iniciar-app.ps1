$ErrorActionPreference = 'Stop'

$mysql = Get-Command mysql.exe -ErrorAction SilentlyContinue
if (-not $mysql) {
    throw 'No se encontro mysql.exe. Agrega la carpeta bin de MySQL al PATH.'
}

$javaHome = 'C:\Program Files\Eclipse Adoptium\jdk-25.0.4.101-hotspot'
$maven = 'C:\Users\salam\.maven\apache-maven-3.9.15\maven-3.9.15\bin\mvn.cmd'

if (-not (Test-Path "$javaHome\bin\java.exe")) {
    throw "No se encontro Java 25 en $javaHome"
}
if (-not (Test-Path $maven)) {
    throw "No se encontro Maven en $maven"
}

Write-Host 'Introduce la contrasena del administrador de MySQL:' -ForegroundColor Yellow
$sql = @'
CREATE DATABASE IF NOT EXISTS alasmalas_db;
CREATE USER IF NOT EXISTS 'Anderson'@'localhost' IDENTIFIED BY '1118530790';
ALTER USER 'Anderson'@'localhost' IDENTIFIED BY '1118530790';
GRANT ALL PRIVILEGES ON alasmalas_db.* TO 'Anderson'@'localhost';
FLUSH PRIVILEGES;
'@

$sql | & $mysql.Source -u root -p
if ($LASTEXITCODE -ne 0) {
    throw 'MySQL rechazo la operacion. Comprueba la contrasena de root.'
}

$env:JAVA_HOME = $javaHome
$env:Path = "$javaHome\bin;$env:Path"

Write-Host 'Base de datos configurada. Arrancando aplicacion en http://localhost:8080 ...' -ForegroundColor Green
& $maven spring-boot:run
exit $LASTEXITCODE
